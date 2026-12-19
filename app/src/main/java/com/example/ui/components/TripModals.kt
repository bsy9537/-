package com.example.ui.components

import android.app.DatePickerDialog
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CurrencyType
import com.example.data.ExpenseCategory
import com.example.data.FormatUtils
import com.example.data.PlaceCategory
import com.example.data.Trip
import com.example.ui.theme.BudgetOverRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KakaoInk
import com.example.ui.theme.KakaoYellow
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.SubtleDivider
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

@Composable
private fun TripDialogShell(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 680.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "닫기",
                            tint = InkSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                content()
            }
        }
    }
}

@Composable
private fun tripInputColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MintPrimary,
    unfocusedBorderColor = SubtleDivider,
    focusedLabelColor = MintDark,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite,
)

@Composable
fun NewTripDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, destination: String, startDate: String, daysCount: Int, budget: Long, membersRaw: String) -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(FormatUtils.todayIso()) }
    var daysCount by remember { mutableStateOf("4") }
    var budget by remember { mutableStateOf("1000000") }
    var members by remember { mutableStateOf("나, 친구") }

    TripDialogShell(title = "새 여행 만들기", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("여행 이름") },
                placeholder = { Text("예: 타이베이 3박 4일") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("new_trip_title_input"),
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("여행지") },
                placeholder = { Text("예: 타이베이, 대만") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SubtleDivider),
                    color = PureWhite,
                    modifier = Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    startDate = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH),
                            ).show()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "출발일 선택",
                            tint = MintDark,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("출발일", style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 10.sp))
                            Text(startDate, style = MaterialTheme.typography.bodyMedium.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
                OutlinedTextField(
                    value = daysCount,
                    onValueChange = { daysCount = it.filter(Char::isDigit).take(2) },
                    label = { Text("일수") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = tripInputColors(),
                    modifier = Modifier.weight(0.8f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it.filter(Char::isDigit) },
                    label = { Text("예산 (원)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = tripInputColors(),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = members,
                    onValueChange = { members = it },
                    label = { Text("동행자 (쉼표)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = tripInputColors(),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && destination.isNotBlank()) {
                        onCreate(
                            title,
                            destination,
                            startDate,
                            daysCount.toIntOrNull() ?: 4,
                            budget.toLongOrNull() ?: 0L,
                            members,
                        )
                    }
                },
                enabled = title.isNotBlank() && destination.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_new_trip_button"),
            ) {
                Text("여행 생성하기", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddItineraryDialog(
    selectedDay: Int,
    onDismiss: () -> Unit,
    onAdd: (time: String, category: String, title: String, memo: String, estCost: Long, lat: Double?, lng: Double?) -> Unit,
) {
    var time by remember { mutableStateOf("12:00") }
    var category by remember { mutableStateOf(PlaceCategory.FOOD.key) }
    var title by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }
    var estCost by remember { mutableStateOf("0") }
    var latText by remember { mutableStateOf("") }
    var lngText by remember { mutableStateOf("") }

    TripDialogShell(title = "DAY $selectedDay 일정 추가", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("카테고리", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlaceCategory.entries.forEach { cat ->
                    val selected = category == cat.key
                    val catColor = Color(cat.colorHex)
                    Surface(
                        color = if (selected) catColor else Color(cat.bgHex),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { category = cat.key },
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else catColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("시간 (HH:mm)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = tripInputColors(),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = estCost,
                    onValueChange = { estCost = it.filter(Char::isDigit) },
                    label = { Text("예상 비용 (원)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = tripInputColors(),
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("장소 / 일정명") },
                placeholder = { Text("예: 딘타이펑 본점") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("itinerary_title_input"),
            )
            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = { Text("메모 (선택)") },
                placeholder = { Text("예: 웨이팅 앱 미리 예약") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Surface(
                color = SoftGraySurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SubtleDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "지도 좌표 (선택 · 거리 계산용)",
                            style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary, fontSize = 11.sp),
                        )
                        Text(
                            text = "미입력 시 핀 생략",
                            style = MaterialTheme.typography.labelSmall.copy(color = MintDark, fontSize = 10.sp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            placeholder = { Text("위도 34.6687", fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            colors = tripInputColors(),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = { lngText = it },
                            placeholder = { Text("경도 135.5014", fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            colors = tripInputColors(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            time,
                            category,
                            title,
                            memo,
                            estCost.toLongOrNull() ?: 0L,
                            latText.toDoubleOrNull(),
                            lngText.toDoubleOrNull(),
                        )
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_itinerary_button"),
            ) {
                Text("추가하기", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ExchangeRateDialog(
    trip: Trip,
    onDismiss: () -> Unit,
    onSave: (jpy: Double, twd: Double, usd: Double, eur: Double) -> Unit,
) {
    val rates = trip.exchangeRates
    var jpy by remember { mutableStateOf(rates.JPY.toString()) }
    var twd by remember { mutableStateOf(rates.TWD.toString()) }
    var usd by remember { mutableStateOf(rates.USD.toString()) }
    var eur by remember { mutableStateOf(rates.EUR.toString()) }

    TripDialogShell(title = "환율 설정 (1 외화당 KRW)", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = jpy,
                onValueChange = { jpy = it },
                label = { Text("🇯🇵 JPY (일본 엔 / ¥)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = twd,
                onValueChange = { twd = it },
                label = { Text("🇹🇼 TWD (대만 달러 / NT$)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = usd,
                onValueChange = { usd = it },
                label = { Text("🇺🇸 USD (미국 달러 / $)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = eur,
                onValueChange = { eur = it },
                label = { Text("🇪🇺 EUR (유로 / €)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        jpy.toDoubleOrNull() ?: 9.2,
                        twd.toDoubleOrNull() ?: 40.64,
                        usd.toDoubleOrNull() ?: 1380.0,
                        eur.toDoubleOrNull() ?: 1500.0,
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_rates_button"),
            ) {
                Text("저장 및 재계산", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddExpenseDialog(
    trip: Trip,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onAdd: (day: Int, category: String, title: String, currency: String, amount: Double, payer: String) -> Unit,
) {
    var selectedDay by remember { mutableStateOf(defaultDay.coerceIn(1, trip.days.size.coerceAtLeast(1))) }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD.label) }
    var title by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(CurrencyType.KRW.code) }
    var amountText by remember { mutableStateOf("") }
    var payer by remember { mutableStateOf(trip.members.firstOrNull() ?: "나") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val previewKrw = (amount * trip.exchangeRates.rateFor(currency)).roundToLong()

    TripDialogShell(title = "지출 내역 추가", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("일차", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                trip.days.forEach { d ->
                    val selected = selectedDay == d.day
                    Surface(
                        color = if (selected) InkDark else SoftGraySurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedDay = d.day },
                    ) {
                        Text(
                            text = "DAY ${d.day}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else InkPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Text("카테고리", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    val selected = category == cat.label
                    val cColor = Color(cat.colorHex)
                    Surface(
                        color = if (selected) cColor else SoftGraySurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { category = cat.label },
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else InkPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("항목명") },
                placeholder = { Text("예: 딘타이펑 샤오롱바오") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("expense_title_input"),
            )

            Text("통화", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CurrencyType.entries.forEach { c ->
                    val selected = currency == c.code
                    Surface(
                        color = if (selected) MintLight else SoftGraySurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (selected) MintPrimary else SubtleDivider),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { currency = c.code },
                    ) {
                        Text(
                            text = "${c.code} (${c.symbol})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) MintDark else InkSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("금액 ($currency)") },
                placeholder = { Text("1000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
            )

            if (currency != "KRW" && amount > 0.0) {
                Text(
                    text = "≈ ${FormatUtils.formatKRW(previewKrw)} (현재 설정 환율 기준)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MintDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    ),
                )
            }

            Text("결제자", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                trip.members.forEach { m ->
                    val selected = payer == m
                    Surface(
                        color = if (selected) MintPrimary else SoftGraySurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { payer = m },
                    ) {
                        Text(
                            text = m,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else InkPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && amount > 0.0) {
                        onAdd(selectedDay, category, title, currency, amount, payer)
                    }
                },
                enabled = title.isNotBlank() && amount > 0.0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_expense_button"),
            ) {
                Text("지출 추가하기", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddReservationDialog(
    onDismiss: () -> Unit,
    onAdd: (type: String, title: String, ref: String, memo: String) -> Unit,
) {
    val types = listOf("항공", "숙소", "티켓", "메모")
    var selectedType by remember { mutableStateOf("항공") }
    var title by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }

    TripDialogShell(title = "예약 / 메모 추가", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("분류", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                types.forEach { t ->
                    val selected = selectedType == t
                    Surface(
                        color = if (selected) MintPrimary else SoftGraySurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedType = t },
                    ) {
                        Text(
                            text = t,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) PureWhite else InkPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("제목") },
                placeholder = { Text("예: 타이베이 호텔 예약") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("reservation_title_input"),
            )
            OutlinedTextField(
                value = ref,
                onValueChange = { ref = it },
                label = { Text("예약 번호 (선택)") },
                placeholder = { Text("예: ABC-12345") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = { Text("상세 메모") },
                placeholder = { Text("체크인 시간, 주의사항 등") },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = tripInputColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (title.isNotBlank()) onAdd(selectedType, title, ref, memo)
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_reservation_button"),
            ) {
                Text("저장하기", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InviteShareDialog(
    trip: Trip,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val inviteMsg = remember(trip) { FormatUtils.buildInviteMessage(trip) }

    TripDialogShell(title = "친구 초대 및 공유", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                color = MintSoft,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MintBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "6자리 초대 코드",
                        style = MaterialTheme.typography.labelMedium.copy(color = MintDark),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = trip.inviteCode,
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 6.sp,
                        ),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(trip.inviteCode))
                            onToast("초대 코드가 복사되었습니다!")
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PureWhite,
                            contentColor = MintDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("코드 복사", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, inviteMsg)
                    }
                    context.startActivity(Intent.createChooser(intent, "여행 초대 공유하기"))
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InkDark, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("초대 메시지 공유하기", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(inviteMsg))
                    onToast("메신저 초대 문구가 복사되었습니다!")
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KakaoYellow, contentColor = KakaoInk),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("카카오톡/메신저 문구 복사", style = MaterialTheme.typography.labelLarge)
            }

            HorizontalDivider(color = HairlineDivider)

            Text(
                text = "함께하는 동행자 (${trip.members.size}명)",
                style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                trip.members.forEachIndexed { idx, member ->
                    Surface(
                        color = SoftGraySurface,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (idx == 0) "대표 · $member" else member,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = InkPrimary,
                                fontWeight = FontWeight.Medium,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BackupShareDialog(
    trip: Trip,
    canDeleteTrip: Boolean,
    onDismiss: () -> Unit,
    onExportJsonClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onResetSampleClick: () -> Unit,
    onDeleteTripClick: () -> Unit,
) {
    val context = LocalContext.current

    TripDialogShell(title = "공유 및 데이터 백업", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val summary = FormatUtils.buildItinerarySummaryText(trip)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, trip.title)
                        putExtra(Intent.EXTRA_TEXT, summary)
                    }
                    context.startActivity(Intent.createChooser(intent, "일정표 요약 공유하기"))
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("일정표 텍스트 요약 공유", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onExportJsonClick,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SubtleDivider),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = InkDark,
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("JSON 백업 파일 저장", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onImportJsonClick,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SubtleDivider),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SoftGraySurface,
                    contentColor = InkSecondary,
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("JSON 파일 복원하기", style = MaterialTheme.typography.labelLarge)
            }

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onResetSampleClick) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MintDark, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("오사카 샘플 복원", color = MintDark, style = MaterialTheme.typography.labelMedium)
                }
                if (canDeleteTrip) {
                    TextButton(onClick = onDeleteTripClick) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = BudgetOverRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("현재 여행 삭제", color = BudgetOverRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
