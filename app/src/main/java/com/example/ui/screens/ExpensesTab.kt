package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpenseCategory
import com.example.data.FormatUtils
import com.example.data.SettlementCalculator
import com.example.data.Trip
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.SubtleDivider
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpensesTabContent(
    trip: Trip,
    onOpenExchangeRateModal: () -> Unit,
    onOpenAddExpenseModal: () -> Unit,
    onDeleteExpense: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rates = trip.exchangeRates
    val settlement = remember(trip.expenses, trip.members) { SettlementCalculator.calculate(trip) }
    val categoryTotals = remember(trip.expenses) {
        ExpenseCategory.allLabels.associateWith { label ->
            trip.expenses.filter { it.category == label }.sumOf { it.krwAmount }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Exchange Rate Strip + Actions
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SubtleDivider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RateChip("JPY 100¥", "${FormatUtils.formatNumber((rates.JPY * 100).roundToLong())}원")
                RateChip("TWD 1 NT$", "${rates.TWD}원")
                RateChip("USD 1$", "${FormatUtils.formatNumber(rates.USD.roundToLong())}원")
                RateChip("EUR 1€", "${FormatUtils.formatNumber(rates.EUR.roundToLong())}원")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onOpenExchangeRateModal,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SubtleDivider),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = InkPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("exchange_rate_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "환율 설정",
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "환율 설정",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Button(
                onClick = onOpenAddExpenseModal,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("add_expense_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "지출 추가",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "지출 추가",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        // Category Donut Chart Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.8f)),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "카테고리별 지출",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ExpenseDonutChart(
                            totals = categoryTotals,
                            totalAmount = settlement.totalSpent,
                            modifier = Modifier.size(144.dp),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "총 지출",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkMuted),
                            )
                            Text(
                                text = FormatUtils.formatKRW(settlement.totalSpent),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                ),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        ExpenseCategory.entries.forEach { cat ->
                            val value = categoryTotals[cat.label] ?: 0L
                            val pct = if (settlement.totalSpent > 0L) ((value.toDouble() / settlement.totalSpent) * 100).toInt() else 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(cat.colorHex)),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (value > 0) InkPrimary else InkMuted,
                                            fontWeight = if (value > 0) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                    )
                                }
                                Text(
                                    text = if (value > 0) "${pct}%" else "-",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (value > 0) InkDark else InkMuted,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1/N Automatic Settlement Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.8f)),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "1/N 자동 정산",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Surface(
                        color = MintLight,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "1인당 ${FormatUtils.formatKRW(settlement.perPerson)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MintDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (settlement.transfers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftGraySurface)
                            .padding(vertical = 22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "정산할 금액이 없습니다!",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        settlement.transfers.forEach { t ->
                            Surface(
                                color = MintSoft,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MintBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = t.from,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = InkDark,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "에게 송금",
                                            tint = InkMuted,
                                            modifier = Modifier
                                                .padding(horizontal = 6.dp)
                                                .size(16.dp),
                                        )
                                        Text(
                                            text = t.to,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = InkDark,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                    Text(
                                        text = FormatUtils.formatKRW(t.amount),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = MintDark,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineDivider)
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    trip.members.forEach { member ->
                        val paid = settlement.paidByMember[member] ?: 0L
                        Surface(
                            color = SoftGraySurface,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "$member: ${FormatUtils.formatKRW(paid)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = InkSecondary,
                                    fontSize = 11.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        // Detailed Expenses Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.8f)),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "상세 지출 내역 (${trip.expenses.size}건)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                HorizontalDivider(color = HairlineDivider)

                if (trip.expenses.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(34.dp),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "지출 내역이 없습니다",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                        )
                    }
                } else {
                    trip.expenses.forEachIndexed { idx, expense ->
                        val catColor = Color(ExpenseCategory.colorFor(expense.category))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        color = catColor,
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = expense.category,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = PureWhite,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = "DAY ${expense.day} · ${expense.payer}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = InkMuted,
                                            fontSize = 11.sp,
                                        ),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = expense.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = InkDark,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = FormatUtils.formatKRW(expense.krwAmount),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkDark,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                if (expense.currency != "KRW") {
                                    Text(
                                        text = FormatUtils.formatForeignCurrency(expense.amount, expense.currency),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = InkMuted,
                                            fontSize = 10.sp,
                                        ),
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteExpense(expense.id) },
                                modifier = Modifier.testTag("delete_expense_$idx"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "지출 삭제",
                                    tint = InkMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (idx < trip.expenses.lastIndex) {
                            HorizontalDivider(
                                color = HairlineDivider,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RateChip(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label = ",
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkSecondary,
                fontSize = 11.sp,
            ),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkDark,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
        )
    }
}

@Composable
private fun ExpenseDonutChart(
    totals: Map<String, Long>,
    totalAmount: Long,
    modifier: Modifier = Modifier,
) {
    val sweepScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "donut_sweep",
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 22.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        if (totalAmount <= 0L) {
            drawArc(
                color = SubtleDivider,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            return@Canvas
        }

        var startAngle = -90f
        ExpenseCategory.entries.forEach { cat ->
            val value = totals[cat.label] ?: 0L
            if (value > 0L) {
                val sweep = (value.toFloat() / totalAmount.toFloat()) * 360f * sweepScale
                drawArc(
                    color = Color(cat.colorHex),
                    startAngle = startAngle,
                    sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                startAngle += sweep
            }
        }
    }
}
