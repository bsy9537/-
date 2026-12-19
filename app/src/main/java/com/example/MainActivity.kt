package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FormatUtils
import com.example.ui.ActiveModal
import com.example.ui.PlannerTab
import com.example.ui.TripMateViewModel
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddItineraryDialog
import com.example.ui.components.AddReservationDialog
import com.example.ui.components.BackupShareDialog
import com.example.ui.components.ExchangeRateDialog
import com.example.ui.components.HeroSummaryCard
import com.example.ui.components.InviteShareDialog
import com.example.ui.components.NewTripDialog
import com.example.ui.components.TripMateTopBar
import com.example.ui.screens.ChecklistTabContent
import com.example.ui.screens.ExpensesTabContent
import com.example.ui.screens.ItineraryTabContent
import com.example.ui.screens.ReservationsTabContent
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.TripMateTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripMateTheme {
                TripMateApp()
            }
        }
    }
}

@Composable
fun TripMateApp(
    viewModel: TripMateViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    viewModel.closeModal()
                    viewModel.notifyMessage("백업 파일이 저장되었습니다.")
                }.onFailure {
                    viewModel.notifyMessage("백업 저장 중 오류가 발생했습니다.")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }
                }.onSuccess { raw ->
                    if (!raw.isNullOrBlank()) {
                        viewModel.importBackupJson(raw)
                    } else {
                        viewModel.notifyMessage("빈 파일입니다.")
                    }
                }.onFailure {
                    viewModel.notifyMessage("파일을 읽는 중 오류가 발생했습니다.")
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground),
    ) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = SlateBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TripMateTopBar(
                    trips = state.trips,
                    activeTrip = state.activeTrip,
                    onSelectTrip = viewModel::switchTrip,
                    onNewTripClick = { viewModel.openModal(ActiveModal.NewTrip) },
                    onInviteClick = { viewModel.openModal(ActiveModal.InviteShare) },
                    onBackupClick = { viewModel.openModal(ActiveModal.BackupShare) },
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    TripMateBottomNavigationBar(
                        currentTab = state.currentTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            val trip = state.activeTrip
            if (state.isLoading || trip == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MintPrimary)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = PureWhite,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PlannerTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MintDark,
                                        selectedTextColor = MintDark,
                                        indicatorColor = MintLight,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary,
                                    ),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 820.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 28.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            item(key = "hero_summary") {
                                HeroSummaryCard(trip = trip)
                            }

                            item(key = "tab_content") {
                                Crossfade(
                                    targetState = state.currentTab,
                                    animationSpec = tween(durationMillis = 180),
                                    label = "tab_crossfade",
                                ) { tab ->
                                    when (tab) {
                                        PlannerTab.ITINERARY -> ItineraryTabContent(
                                            trip = trip,
                                            selectedDay = state.selectedDay,
                                            isMapCollapsed = state.isMapCollapsed,
                                            useSchematicMap = state.mapUseSchematic,
                                            focusRequest = state.focusItemTrigger,
                                            onSelectDay = viewModel::selectDay,
                                            onAddItineraryClick = { viewModel.openModal(ActiveModal.AddItinerary) },
                                            onToggleMapCollapse = viewModel::toggleMapCollapsed,
                                            onToggleMapMode = viewModel::toggleMapMode,
                                            onFocusOnMap = viewModel::focusOnMap,
                                            onMoveItem = viewModel::moveItineraryItem,
                                            onDeleteItem = viewModel::deleteItineraryItem,
                                        )

                                        PlannerTab.EXPENSES -> ExpensesTabContent(
                                            trip = trip,
                                            onOpenExchangeRateModal = { viewModel.openModal(ActiveModal.ExchangeRates) },
                                            onOpenAddExpenseModal = { viewModel.openModal(ActiveModal.AddExpense) },
                                            onDeleteExpense = viewModel::deleteExpense,
                                        )

                                        PlannerTab.CHECKLIST -> ChecklistTabContent(
                                            trip = trip,
                                            onAddChecklist = viewModel::addChecklistItem,
                                            onToggleChecklist = viewModel::toggleChecklistItem,
                                            onDeleteChecklist = viewModel::deleteChecklistItem,
                                        )

                                        PlannerTab.RESERVATIONS -> ReservationsTabContent(
                                            trip = trip,
                                            onOpenAddReservation = { viewModel.openModal(ActiveModal.AddReservation) },
                                            onDeleteReservation = viewModel::deleteReservation,
                                            onCopiedMessage = viewModel::notifyMessage,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modal Host
        val activeTrip = state.activeTrip
        when (state.activeModal) {
            ActiveModal.None -> Unit
            ActiveModal.NewTrip -> NewTripDialog(
                onDismiss = viewModel::closeModal,
                onCreate = viewModel::createTrip,
            )

            ActiveModal.AddItinerary -> if (activeTrip != null) {
                AddItineraryDialog(
                    selectedDay = state.selectedDay,
                    onDismiss = viewModel::closeModal,
                    onAdd = viewModel::addItineraryItem,
                )
            }

            ActiveModal.ExchangeRates -> if (activeTrip != null) {
                ExchangeRateDialog(
                    trip = activeTrip,
                    onDismiss = viewModel::closeModal,
                    onSave = viewModel::saveExchangeRates,
                )
            }

            ActiveModal.AddExpense -> if (activeTrip != null) {
                AddExpenseDialog(
                    trip = activeTrip,
                    defaultDay = state.selectedDay,
                    onDismiss = viewModel::closeModal,
                    onAdd = viewModel::addExpense,
                )
            }

            ActiveModal.AddReservation -> if (activeTrip != null) {
                AddReservationDialog(
                    onDismiss = viewModel::closeModal,
                    onAdd = viewModel::addReservation,
                )
            }

            ActiveModal.InviteShare -> if (activeTrip != null) {
                InviteShareDialog(
                    trip = activeTrip,
                    onDismiss = viewModel::closeModal,
                    onToast = viewModel::notifyMessage,
                )
            }

            ActiveModal.BackupShare -> if (activeTrip != null) {
                BackupShareDialog(
                    trip = activeTrip,
                    canDeleteTrip = state.trips.size > 1,
                    onDismiss = viewModel::closeModal,
                    onExportJsonClick = {
                        exportLauncher.launch("tripmate_backup_${FormatUtils.todayIso()}.json")
                    },
                    onImportJsonClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    onResetSampleClick = viewModel::resetSampleTrip,
                    onDeleteTripClick = viewModel::deleteCurrentTrip,
                )
            }
        }
    }
}

@Composable
private fun TripMateBottomNavigationBar(
    currentTab: PlannerTab,
    onSelectTab: (PlannerTab) -> Unit,
) {
    Surface(
        color = PureWhite,
        border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.8f)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlannerTab.entries.forEach { tab ->
                val selected = currentTab == tab
                Surface(
                    color = if (selected) MintPrimary else PureWhite,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("tab_${tab.route}"),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = tab.label,
                            tint = if (selected) PureWhite else InkSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else InkDark,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: PlannerTab, selected: Boolean) = when (tab) {
    PlannerTab.ITINERARY -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    PlannerTab.EXPENSES -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    PlannerTab.CHECKLIST -> if (selected) Icons.Rounded.CheckBox else Icons.Outlined.CheckBox
    PlannerTab.RESERVATIONS -> if (selected) Icons.Rounded.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
}
