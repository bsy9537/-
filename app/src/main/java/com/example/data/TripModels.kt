package com.example.data

import com.squareup.moshi.JsonClass
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

enum class PlaceCategory(
    val key: String,
    val label: String,
    val colorHex: Long,
    val bgHex: Long,
) {
    FOOD("food", "맛집", 0xFFF97316, 0xFFFFF7ED),
    SIGHT("sight", "관광", 0xFF36C5B2, 0xFFE6F9F6),
    CAFE("cafe", "카페", 0xFF8B5CF6, 0xFFF5F3FF),
    SHOPPING("shopping", "쇼핑", 0xFFEC4899, 0xFFFDF2F8),
    HOTEL("hotel", "숙소", 0xFF3B82F6, 0xFFEFF6FF),
    MOVE("move", "이동", 0xFF6B7280, 0xFFF3F4F6);

    companion object {
        fun fromKey(key: String?): PlaceCategory =
            entries.firstOrNull { it.key == key } ?: SIGHT
    }
}

enum class ExpenseCategory(val label: String, val colorHex: Long) {
    FOOD("식비", 0xFFF97316),
    TRANSPORT("교통", 0xFF3B82F6),
    HOTEL("숙박", 0xFF8B5CF6),
    SHOPPING("쇼핑", 0xFFEC4899),
    TICKET("입장료", 0xFF36C5B2),
    ETC("기타", 0xFF9CA3AF);

    companion object {
        val allLabels: List<String> = entries.map { it.label }
        fun colorFor(label: String): Long =
            entries.firstOrNull { it.label == label }?.colorHex ?: 0xFF9CA3AF
    }
}

enum class CurrencyType(val code: String, val displayLabel: String, val symbol: String) {
    KRW("KRW", "KRW (원화 / ₩)", "₩"),
    JPY("JPY", "JPY (엔화 / ¥)", "¥"),
    TWD("TWD", "TWD (대만 달러 / NT$)", "NT$"),
    USD("USD", "USD (미국 달러 / $)", "$"),
    EUR("EUR", "EUR (유로 / €)", "€");

    companion object {
        fun fromCode(code: String): CurrencyType =
            entries.firstOrNull { it.code == code } ?: KRW
    }
}

@JsonClass(generateAdapter = true)
data class ExchangeRates(
    val KRW: Double = 1.0,
    val JPY: Double = 9.2,
    val TWD: Double = 40.64,
    val USD: Double = 1380.0,
    val EUR: Double = 1500.0,
) {
    fun rateFor(currencyCode: String): Double = when (currencyCode) {
        "JPY" -> JPY
        "TWD" -> TWD
        "USD" -> USD
        "EUR" -> EUR
        else -> KRW
    }
}

@JsonClass(generateAdapter = true)
data class ItineraryItem(
    val id: String,
    val time: String,
    val title: String,
    val category: String,
    val memo: String = "",
    val estCost: Long = 0L,
    val lat: Double? = null,
    val lng: Double? = null,
) {
    val hasValidCoords: Boolean
        get() = lat != null && lng != null && !lat.isNaN() && !lng.isNaN()
}

@JsonClass(generateAdapter = true)
data class TripDay(
    val day: Int,
    val date: String,
    val items: List<ItineraryItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ExpenseItem(
    val id: String,
    val day: Int,
    val date: String,
    val category: String,
    val title: String,
    val amount: Double,
    val currency: String = "KRW",
    val krwAmount: Long,
    val payer: String,
)

@JsonClass(generateAdapter = true)
data class ChecklistItem(
    val id: String,
    val category: String,
    val text: String,
    val checked: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class ReservationItem(
    val id: String,
    val type: String,
    val title: String,
    val ref: String = "",
    val memo: String = "",
)

@JsonClass(generateAdapter = true)
data class Trip(
    val id: String,
    val inviteCode: String,
    val title: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val budget: Long,
    val members: List<String>,
    val exchangeRates: ExchangeRates = ExchangeRates(),
    val days: List<TripDay> = emptyList(),
    val expenses: List<ExpenseItem> = emptyList(),
    val checklist: List<ChecklistItem> = emptyList(),
    val reservations: List<ReservationItem> = emptyList(),
)

data class SettlementTransfer(
    val from: String,
    val to: String,
    val amount: Long,
)

data class SettlementSummary(
    val totalSpent: Long,
    val perPerson: Long,
    val paidByMember: Map<String, Long>,
    val transfers: List<SettlementTransfer>,
)

object GeoUtils {
    private const val EARTH_RADIUS_KM = 6371.0

    fun calcDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun formatDistance(km: Double): String {
        return if (km < 1.0) {
            "${(km * 1000).roundToInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", km)
        }
    }

    fun totalDayDistanceKm(items: List<ItineraryItem>): Double {
        var total = 0.0
        for (i in 0 until items.lastIndex) {
            val a = items[i]
            val b = items[i + 1]
            if (a.hasValidCoords && b.hasValidCoords) {
                total += calcDistanceKm(a.lat!!, a.lng!!, b.lat!!, b.lng!!)
            }
        }
        return total
    }

    fun hasAnyRouteSegment(items: List<ItineraryItem>): Boolean {
        for (i in 0 until items.lastIndex) {
            if (items[i].hasValidCoords && items[i + 1].hasValidCoords) return true
        }
        return false
    }
}

object SettlementCalculator {
    fun calculate(trip: Trip): SettlementSummary {
        val totalSpent = trip.expenses.sumOf { it.krwAmount }
        val members = if (trip.members.isNotEmpty()) trip.members else listOf("나")
        val perPersonExact = totalSpent.toDouble() / members.size

        val paid = members.associateWith { 0L }.toMutableMap()
        for (expense in trip.expenses) {
            paid[expense.payer] = (paid[expense.payer] ?: 0L) + expense.krwAmount
        }

        data class MutableBalance(val name: String, var balance: Double)

        val balances = members.map { name ->
            MutableBalance(name, (paid[name] ?: 0L).toDouble() - perPersonExact)
        }

        val debtors = balances.filter { it.balance < -1.0 }
            .map { MutableBalance(it.name, -it.balance) }
            .sortedByDescending { it.balance }
            .toMutableList()
        val creditors = balances.filter { it.balance > 1.0 }
            .map { MutableBalance(it.name, it.balance) }
            .sortedByDescending { it.balance }
            .toMutableList()

        val transfers = mutableListOf<SettlementTransfer>()
        var i = 0
        var j = 0
        while (i < debtors.size && j < creditors.size) {
            val amt = minOf(debtors[i].balance, creditors[j].balance)
            if (amt >= 10.0) {
                transfers += SettlementTransfer(
                    from = debtors[i].name,
                    to = creditors[j].name,
                    amount = amt.roundToLong(),
                )
            }
            debtors[i].balance -= amt
            creditors[j].balance -= amt
            if (debtors[i].balance < 1.0) i++
            if (creditors[j].balance < 1.0) j++
        }

        return SettlementSummary(
            totalSpent = totalSpent,
            perPerson = perPersonExact.roundToLong(),
            paidByMember = paid,
            transfers = transfers,
        )
    }
}

object FormatUtils {
    private val krNumberFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale.KOREA)

    fun formatKRW(amount: Long): String = "${krNumberFormat.format(amount)}원"

    fun formatNumber(value: Number): String = krNumberFormat.format(value)

    fun formatForeignCurrency(amount: Double, currencyCode: String): String {
        val formatted = if (amount % 1.0 == 0.0) {
            krNumberFormat.format(amount.toLong())
        } else {
            String.format(Locale.KOREA, "%,.2f", amount)
        }
        return when (currencyCode) {
            "TWD" -> "NT$ $formatted"
            "JPY" -> "¥ $formatted"
            "USD" -> "$ $formatted"
            "EUR" -> "€ $formatted"
            else -> "${formatted}원"
        }
    }

    fun getDDay(startDateStr: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val targetDate = sdf.parse(startDateStr) ?: return ""
            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val targetCal = Calendar.getInstance().apply {
                time = targetDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffDays = ((targetCal.timeInMillis - todayCal.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
            when {
                diffDays > 0 -> "D-$diffDays"
                diffDays == 0 -> "D-DAY"
                else -> "D+${abs(diffDays)}"
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun shortDate(dateStr: String): String =
        if (dateStr.length >= 10) dateStr.substring(5) else dateStr

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    fun generateId(prefix: String = "id"): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(7)}"

    fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(6) { append(chars.random()) }
        }
    }

    fun buildInviteMessage(trip: Trip): String {
        return "[트립메이트] '${trip.title}' 여행에 초대합니다!\n" +
            "• 여행지: ${trip.destination}\n" +
            "• 일정: ${trip.startDate} ~ ${trip.endDate}\n" +
            "• 동행자: ${trip.members.joinToString(", ")}\n" +
            "• 초대 코드: ${trip.inviteCode}"
    }

    fun buildItinerarySummaryText(trip: Trip): String {
        val sb = StringBuilder()
        sb.appendLine("✈️ ${trip.title} (${trip.destination})")
        sb.appendLine("📅 ${trip.startDate} ~ ${trip.endDate} | 동행: ${trip.members.joinToString(", ")}")
        sb.appendLine("💰 예산: ${formatKRW(trip.budget)} / 총 지출: ${formatKRW(trip.expenses.sumOf { it.krwAmount })}")
        sb.appendLine()
        for (day in trip.days) {
            sb.appendLine("[DAY ${day.day} · ${day.date}]")
            if (day.items.isEmpty()) {
                sb.appendLine("  - 등록된 일정 없음")
            } else {
                day.items.forEachIndexed { idx, item ->
                    val cat = PlaceCategory.fromKey(item.category).label
                    sb.append("  ${idx + 1}. ${item.time} [$cat] ${item.title}")
                    if (item.estCost > 0) sb.append(" (예상 ${formatKRW(item.estCost)})")
                    sb.appendLine()
                    if (item.memo.isNotBlank()) sb.appendLine("     메모: ${item.memo}")
                }
            }
            sb.appendLine()
        }
        val summary = SettlementCalculator.calculate(trip)
        if (summary.transfers.isNotEmpty()) {
            sb.appendLine("[1/N 자동 정산 (1인당 ${formatKRW(summary.perPerson)})]")
            summary.transfers.forEach { t ->
                sb.appendLine("  • ${t.from} → ${t.to}: ${formatKRW(t.amount)}")
            }
        }
        return sb.toString().trim()
    }
}

object SampleData {
    fun createSampleOsakaTrip(): Trip {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 14)
        val d1 = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val d2 = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val d3 = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val d4 = sdf.format(cal.time)
        val rates = ExchangeRates()

        return Trip(
            id = "sample_osaka",
            inviteCode = FormatUtils.generateInviteCode(),
            title = "오사카 3박 4일 먹방 여행",
            destination = "오사카, 일본",
            startDate = d1,
            endDate = d4,
            budget = 1_500_000L,
            members = listOf("나", "민수", "지은"),
            exchangeRates = rates,
            days = listOf(
                TripDay(
                    day = 1,
                    date = d1,
                    items = listOf(
                        ItineraryItem("it1", "10:30", "간사이 국제공항 도착", "move", "라피트 특급열차 티켓 교환", 45_000L, 34.4320, 135.2304),
                        ItineraryItem("it2", "12:30", "난바 호텔 체크인 (짐 보관)", "hotel", "체크인은 15시부터", 0L, 34.6686, 135.5013),
                        ItineraryItem("it3", "13:30", "이치란 라멘 도톤보리점", "food", "비밀소스 3배 추천", 35_000L, 34.6691, 135.5031),
                        ItineraryItem("it4", "18:00", "도톤보리 글리코상 & 리버크루즈", "sight", "오사카 주유패스 무료", 0L, 34.6687, 135.5014),
                    ),
                ),
                TripDay(
                    day = 2,
                    date = d2,
                    items = listOf(
                        ItineraryItem("it5", "09:00", "유니버설 스튜디오 재팬", "sight", "슈퍼 닌텐도 월드 오픈런", 270_000L, 34.6654, 135.4323),
                        ItineraryItem("it6", "19:30", "우메다 공중정원 야경", "sight", "일몰 시간 맞춰 방문", 45_000L, 34.7053, 135.4905),
                    ),
                ),
                TripDay(
                    day = 3,
                    date = d3,
                    items = listOf(
                        ItineraryItem("it7", "10:00", "오사카성 & 천수각", "sight", "공원 산책", 18_000L, 34.6873, 135.5262),
                        ItineraryItem("it8", "14:00", "신사이바시 돈키호테 쇼핑", "shopping", "면세 여권 필수 지참", 150_000L, 34.6716, 135.5015),
                    ),
                ),
                TripDay(
                    day = 4,
                    date = d4,
                    items = listOf(
                        ItineraryItem("it9", "11:00", "쿠로몬 시장 브런치", "food", "참치 덮밥 & 가리비 구이", 60_000L, 34.6651, 135.5064),
                        ItineraryItem("it10", "15:00", "간사이 공항 출국", "move", "3시간 전 도착", 45_000L, 34.4320, 135.2304),
                    ),
                ),
            ),
            expenses = listOf(
                ExpenseItem("ex1", 1, d1, "숙박", "난바 호텔 3박 결제", 420_000.0, "KRW", 420_000L, "나"),
                ExpenseItem("ex2", 1, d1, "식비", "이치란 라멘 3인", 3_600.0, "JPY", (3_600.0 * rates.JPY).roundToLong(), "민수"),
                ExpenseItem("ex3", 2, d2, "입장료", "USJ 1일권 3매", 265_000.0, "KRW", 265_000L, "지은"),
                ExpenseItem("ex4", 3, d3, "쇼핑", "돈키호테 간식/기념품", 12_000.0, "JPY", (12_000.0 * rates.JPY).roundToLong(), "나"),
            ),
            checklist = listOf(
                ChecklistItem("ck1", "필수", "여권 (유효기간 6개월 이상)", true),
                ChecklistItem("ck2", "필수", "eSIM / 포켓와이파이 예약", true),
                ChecklistItem("ck3", "필수", "엔화 환전 / 트래블로그 카드", false),
                ChecklistItem("ck4", "전자기기", "110V 돼지코 어댑터 & 보조배터리", false),
                ChecklistItem("ck5", "의류/세면", "편한 운동화 (많이 걸음)", false),
            ),
            reservations = listOf(
                ReservationItem("rs1", "항공", "인천(ICN) ↔ 간사이(KIX) 대한항공", "KE723 / KE724", "수하물 23kg 포함"),
                ReservationItem("rs2", "숙소", "크로스 호텔 오사카", "RES-982341", "도톤보리 도보 2분, 체크인 15:00"),
                ReservationItem("rs3", "티켓", "USJ 1일 스튜디오 패스", "QR-USJ-551", "모바일 바우처 캡처 완료"),
            ),
        )
    }
}
