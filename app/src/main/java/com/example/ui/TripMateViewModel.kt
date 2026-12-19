package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChecklistItem
import com.example.data.ExchangeRates
import com.example.data.ExpenseItem
import com.example.data.FormatUtils
import com.example.data.ItineraryItem
import com.example.data.ReservationItem
import com.example.data.SampleData
import com.example.data.Trip
import com.example.data.TripDay
import com.example.data.TripMateDatabase
import com.example.data.TripRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

enum class PlannerTab(val route: String, val label: String) {
    ITINERARY("itinerary", "일정표"),
    EXPENSES("expenses", "가계부"),
    CHECKLIST("checklist", "체크리스트"),
    RESERVATIONS("reservations", "예약/메모"),
}

sealed interface ActiveModal {
    data object None : ActiveModal
    data object NewTrip : ActiveModal
    data object AddItinerary : ActiveModal
    data object ExchangeRates : ActiveModal
    data object AddExpense : ActiveModal
    data object AddReservation : ActiveModal
    data object InviteShare : ActiveModal
    data object BackupShare : ActiveModal
}

data class TripMateUiState(
    val isLoading: Boolean = true,
    val trips: List<Trip> = emptyList(),
    val activeTripId: String = "",
    val currentTab: PlannerTab = PlannerTab.ITINERARY,
    val selectedDay: Int = 1,
    val isMapCollapsed: Boolean = false,
    val focusItemTrigger: FocusMapRequest? = null,
    val activeModal: ActiveModal = ActiveModal.None,
    val mapUseSchematic: Boolean = false,
) {
    val activeTrip: Trip?
        get() = trips.firstOrNull { it.id == activeTripId } ?: trips.firstOrNull()
}

data class FocusMapRequest(
    val itemId: String,
    val index: Int,
    val nonce: Long = System.nanoTime(),
)

class TripMateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TripRepository(TripMateDatabase.getInstance(application).tripDao())

    private val _uiState = MutableStateFlow(TripMateUiState())
    val uiState: StateFlow<TripMateUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                repository.tripsFlow,
                repository.activeTripIdFlow,
            ) { trips, activeId ->
                Pair(trips, activeId)
            }.collect { (trips, activeId) ->
                val resolvedId = trips.firstOrNull { it.id == activeId }?.id
                    ?: trips.firstOrNull()?.id
                    ?: ""
                val resolvedTrip = trips.firstOrNull { it.id == resolvedId }
                val maxDay = resolvedTrip?.days?.size?.coerceAtLeast(1) ?: 1
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        trips = trips,
                        activeTripId = resolvedId,
                        selectedDay = state.selectedDay.coerceIn(1, maxDay),
                    )
                }
            }
        }
    }

    private fun toast(msg: String) {
        viewModelScope.launch { _messages.emit(msg) }
    }

    fun selectTab(tab: PlannerTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectDay(day: Int) {
        _uiState.update { it.copy(selectedDay = day, focusItemTrigger = null) }
    }

    fun switchTrip(tripId: String) {
        _uiState.update { it.copy(activeTripId = tripId, selectedDay = 1, focusItemTrigger = null) }
        viewModelScope.launch { repository.setActiveTripId(tripId) }
    }

    fun toggleMapCollapsed() {
        _uiState.update { it.copy(isMapCollapsed = !it.isMapCollapsed) }
    }

    fun toggleMapMode() {
        _uiState.update { it.copy(mapUseSchematic = !it.mapUseSchematic) }
    }

    fun focusOnMap(itemId: String, idx: Int) {
        val trip = _uiState.value.activeTrip ?: return
        val day = trip.days.firstOrNull { it.day == _uiState.value.selectedDay } ?: trip.days.firstOrNull() ?: return
        val item = day.items.getOrNull(idx) ?: return
        if (!item.hasValidCoords) {
            toast("이 장소에 등록된 좌표가 없습니다.")
            return
        }
        _uiState.update {
            it.copy(
                isMapCollapsed = false,
                focusItemTrigger = FocusMapRequest(itemId = itemId, index = idx),
            )
        }
    }

    fun openModal(modal: ActiveModal) {
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        _uiState.update { it.copy(activeModal = ActiveModal.None) }
    }

    fun notifyMessage(msg: String) = toast(msg)

    private inline fun mutateActiveTrip(crossinline transform: (Trip) -> Trip) {
        val current = _uiState.value.activeTrip ?: return
        val updated = transform(current)
        viewModelScope.launch {
            repository.upsertTrip(updated)
        }
    }

    // --- Trip CRUD ---
    fun createTrip(
        title: String,
        destination: String,
        startDate: String,
        daysCount: Int,
        budget: Long,
        membersRaw: String,
    ) {
        val count = daysCount.coerceIn(1, 30)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        runCatching { sdf.parse(startDate)?.let { cal.time = it } }
        val days = (1..count).map { dayNum ->
            val dateStr = sdf.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            TripDay(day = dayNum, date = dateStr, items = emptyList())
        }
        val members = membersRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf("나") }

        val newTrip = Trip(
            id = FormatUtils.generateId("trip"),
            inviteCode = FormatUtils.generateInviteCode(),
            title = title.trim(),
            destination = destination.trim(),
            startDate = days.first().date,
            endDate = days.last().date,
            budget = budget.coerceAtLeast(0L),
            members = members,
            exchangeRates = ExchangeRates(),
            days = days,
        )

        viewModelScope.launch {
            repository.upsertTrip(newTrip, sortOrder = System.currentTimeMillis())
            repository.setActiveTripId(newTrip.id)
            _uiState.update { it.copy(selectedDay = 1, activeModal = ActiveModal.None, currentTab = PlannerTab.ITINERARY) }
            toast("새 여행이 생성되었습니다!")
        }
    }

    fun deleteCurrentTrip() {
        val state = _uiState.value
        val current = state.activeTrip ?: return
        if (state.trips.size <= 1) {
            toast("최소 1개의 여행은 유지되어야 합니다.")
            return
        }
        val next = state.trips.firstOrNull { it.id != current.id } ?: return
        viewModelScope.launch {
            repository.deleteTrip(current.id)
            repository.setActiveTripId(next.id)
            _uiState.update { it.copy(selectedDay = 1, activeModal = ActiveModal.None) }
            toast("여행이 삭제되었습니다.")
        }
    }

    // --- Itinerary CRUD ---
    fun addItineraryItem(
        time: String,
        category: String,
        title: String,
        memo: String,
        estCost: Long,
        lat: Double?,
        lng: Double?,
    ) {
        val targetDay = _uiState.value.selectedDay
        mutateActiveTrip { trip ->
            val newItem = ItineraryItem(
                id = FormatUtils.generateId("it"),
                time = time.ifBlank { "12:00" },
                title = title.trim(),
                category = category,
                memo = memo.trim(),
                estCost = estCost.coerceAtLeast(0L),
                lat = lat,
                lng = lng,
            )
            trip.copy(
                days = trip.days.map { day ->
                    if (day.day == targetDay) day.copy(items = day.items + newItem) else day
                },
            )
        }
        closeModal()
        toast("일정이 추가되었습니다.")
    }

    fun moveItineraryItem(dayNum: Int, index: Int, direction: Int) {
        mutateActiveTrip { trip ->
            trip.copy(
                days = trip.days.map { day ->
                    if (day.day != dayNum) return@map day
                    val target = index + direction
                    if (target !in day.items.indices) return@map day
                    val mutable = day.items.toMutableList()
                    val tmp = mutable[index]
                    mutable[index] = mutable[target]
                    mutable[target] = tmp
                    day.copy(items = mutable)
                },
            )
        }
    }

    fun deleteItineraryItem(dayNum: Int, itemId: String) {
        mutateActiveTrip { trip ->
            trip.copy(
                days = trip.days.map { day ->
                    if (day.day == dayNum) day.copy(items = day.items.filterNot { it.id == itemId }) else day
                },
            )
        }
        toast("일정이 삭제되었습니다.")
    }

    // --- Expenses & Rates CRUD ---
    fun saveExchangeRates(jpy: Double, twd: Double, usd: Double, eur: Double) {
        mutateActiveTrip { trip ->
            val rates = ExchangeRates(
                KRW = 1.0,
                JPY = if (jpy > 0) jpy else 9.2,
                TWD = if (twd > 0) twd else 40.64,
                USD = if (usd > 0) usd else 1380.0,
                EUR = if (eur > 0) eur else 1500.0,
            )
            val recalculated = trip.expenses.map { ex ->
                ex.copy(krwAmount = (ex.amount * rates.rateFor(ex.currency)).roundToLong())
            }
            trip.copy(exchangeRates = rates, expenses = recalculated)
        }
        closeModal()
        toast("환율이 저장되었습니다.")
    }

    fun addExpense(
        dayNum: Int,
        category: String,
        title: String,
        currency: String,
        amount: Double,
        payer: String,
    ) {
        mutateActiveTrip { trip ->
            val dayObj = trip.days.firstOrNull { it.day == dayNum } ?: trip.days.firstOrNull()
            val rate = trip.exchangeRates.rateFor(currency)
            val expense = ExpenseItem(
                id = FormatUtils.generateId("ex"),
                day = dayNum,
                date = dayObj?.date ?: trip.startDate,
                category = category,
                title = title.trim(),
                amount = amount.coerceAtLeast(0.0),
                currency = currency,
                krwAmount = (amount.coerceAtLeast(0.0) * rate).roundToLong(),
                payer = payer.ifBlank { trip.members.firstOrNull() ?: "나" },
            )
            trip.copy(expenses = trip.expenses + expense)
        }
        closeModal()
        toast("지출이 추가되었습니다.")
    }

    fun deleteExpense(expenseId: String) {
        mutateActiveTrip { trip ->
            trip.copy(expenses = trip.expenses.filterNot { it.id == expenseId })
        }
        toast("지출 내역이 삭제되었습니다.")
    }

    // --- Checklist CRUD ---
    fun addChecklistItem(category: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        mutateActiveTrip { trip ->
            val item = ChecklistItem(
                id = FormatUtils.generateId("ck"),
                category = category,
                text = clean,
                checked = false,
            )
            trip.copy(checklist = listOf(item) + trip.checklist)
        }
    }

    fun toggleChecklistItem(itemId: String) {
        mutateActiveTrip { trip ->
            trip.copy(
                checklist = trip.checklist.map { item ->
                    if (item.id == itemId) item.copy(checked = !item.checked) else item
                },
            )
        }
    }

    fun deleteChecklistItem(itemId: String) {
        mutateActiveTrip { trip ->
            trip.copy(checklist = trip.checklist.filterNot { it.id == itemId })
        }
    }

    // --- Reservations CRUD ---
    fun addReservation(type: String, title: String, ref: String, memo: String) {
        mutateActiveTrip { trip ->
            val item = ReservationItem(
                id = FormatUtils.generateId("rs"),
                type = type,
                title = title.trim(),
                ref = ref.trim(),
                memo = memo.trim(),
            )
            trip.copy(reservations = listOf(item) + trip.reservations)
        }
        closeModal()
        toast("예약/메모가 저장되었습니다.")
    }

    fun deleteReservation(itemId: String) {
        mutateActiveTrip { trip ->
            trip.copy(reservations = trip.reservations.filterNot { it.id == itemId })
        }
        toast("삭제되었습니다.")
    }

    // --- Backup JSON ---
    suspend fun exportBackupJson(): String = repository.exportAllToJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            repository.importAllFromJson(rawJson)
                .onSuccess { count ->
                    _uiState.update { it.copy(selectedDay = 1, activeModal = ActiveModal.None) }
                    toast("${count}개의 여행 데이터를 복원했습니다.")
                }
                .onFailure {
                    toast("올바른 백업 파일이 아닙니다.")
                }
        }
    }

    fun resetSampleTrip() {
        viewModelScope.launch {
            val sample = SampleData.createSampleOsakaTrip()
            repository.upsertTrip(sample, sortOrder = System.currentTimeMillis())
            repository.setActiveTripId(sample.id)
            _uiState.update { it.copy(selectedDay = 1, activeModal = ActiveModal.None) }
            toast("오사카 샘플 여행이 다시 추가되었습니다.")
        }
    }
}
