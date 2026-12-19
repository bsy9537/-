package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.GeoUtils
import com.example.data.ItineraryItem
import com.example.data.PlaceCategory
import com.example.data.Trip
import com.example.ui.FocusMapRequest
import com.example.ui.components.ItineraryMapCard
import com.example.ui.theme.BudgetOverRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleDivider

@Composable
fun ItineraryTabContent(
    trip: Trip,
    selectedDay: Int,
    isMapCollapsed: Boolean,
    useSchematicMap: Boolean,
    focusRequest: FocusMapRequest?,
    onSelectDay: (Int) -> Unit,
    onAddItineraryClick: () -> Unit,
    onToggleMapCollapse: () -> Unit,
    onToggleMapMode: () -> Unit,
    onFocusOnMap: (String, Int) -> Unit,
    onMoveItem: (Int, Int, Int) -> Unit,
    onDeleteItem: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val currentDay = trip.days.firstOrNull { it.day == selectedDay } ?: trip.days.firstOrNull() ?: return
    val items = currentDay.items
    val dayEstTotal = items.sumOf { it.estCost }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Day pills + Add button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                trip.days.forEach { d ->
                    val isActive = d.day == currentDay.day
                    Surface(
                        color = if (isActive) InkDark else PureWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isActive) InkDark else SubtleDivider),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDay(d.day) }
                            .testTag("day_pill_${d.day}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "DAY ${d.day}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isActive) PureWhite else InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = FormatUtils.shortDate(d.date),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isActive) PureWhite.copy(alpha = 0.72f) else InkSecondary,
                                    fontSize = 11.sp,
                                ),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAddItineraryClick,
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.testTag("add_itinerary_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "일정 추가",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "추가",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        // Collapsible Interactive Map Card
        ItineraryMapCard(
            dayNumber = currentDay.day,
            items = items,
            isCollapsed = isMapCollapsed,
            useSchematic = useSchematicMap,
            focusRequest = focusRequest,
            onToggleCollapse = onToggleMapCollapse,
            onToggleMapMode = onToggleMapMode,
        )

        // Day Timeline Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.75f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DAY ${currentDay.day} 타임라인",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "예상 합계 ${FormatUtils.formatKRW(dayEstTotal)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = InkSecondary,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "등록된 일정이 없습니다",
                            style = MaterialTheme.typography.titleSmall.copy(color = InkSecondary),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "우측 상단 추가 버튼으로 일정을 만들어보세요",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                        )
                    }
                } else {
                    items.forEachIndexed { idx, item ->
                        TimelineItemRow(
                            item = item,
                            index = idx,
                            isFirst = idx == 0,
                            isLast = idx == items.lastIndex,
                            destinationFallback = trip.destination,
                            onFocusMap = { onFocusOnMap(item.id, idx) },
                            onMoveUp = { onMoveItem(currentDay.day, idx, -1) },
                            onMoveDown = { onMoveItem(currentDay.day, idx, 1) },
                            onDelete = { onDeleteItem(currentDay.day, item.id) },
                            onOpenGoogleMap = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                        )

                        // Distance badge between consecutive stops with coords
                        if (idx < items.lastIndex) {
                            val nextItem = items[idx + 1]
                            if (item.hasValidCoords && nextItem.hasValidCoords) {
                                val distKm = GeoUtils.calcDistanceKm(
                                    item.lat!!, item.lng!!,
                                    nextItem.lat!!, nextItem.lng!!,
                                )
                                val dirUrl = "https://www.google.com/maps/dir/?api=1&origin=${item.lat},${item.lng}&destination=${nextItem.lat},${nextItem.lng}"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 48.dp, bottom = 10.dp),
                                ) {
                                    Surface(
                                        color = MintSoft,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, MintBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(dirUrl)))
                                                }
                                            },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Directions,
                                                contentDescription = "구글 지도 길찾기",
                                                tint = MintDark,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${GeoUtils.formatDistance(distKm)} · 구글 지도 길찾기",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MintDark,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineItemRow(
    item: ItineraryItem,
    index: Int,
    isFirst: Boolean,
    isLast: Boolean,
    destinationFallback: String,
    onFocusMap: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onOpenGoogleMap: (String) -> Unit,
) {
    val cat = PlaceCategory.fromKey(item.category)
    val catColor = Color(cat.colorHex)
    val catBg = Color(cat.bgHex)
    val mapUrl = if (item.hasValidCoords) {
        "https://www.google.com/maps/search/?api=1&query=${item.lat},${item.lng}"
    } else {
        "https://www.google.com/maps/search/?api=1&query=${Uri.encode("${item.title} $destinationFallback")}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(bottom = if (isLast) 0.dp else 8.dp),
    ) {
        // Left numbered badge + vertical connector
        Column(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(catColor)
                    .clickable(onClick = onFocusMap),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .padding(top = 4.dp)
                        .background(SubtleDivider),
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right item card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.85f)),
            shadowElevation = 0.5.dp,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onFocusMap),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = item.time,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = InkMuted,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Surface(
                                color = catBg,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = catColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            if (item.hasValidCoords) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "지도 연동",
                                        tint = MintDark,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "지도",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MintDark,
                                            fontSize = 10.sp,
                                        ),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = InkDark,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )

                        if (item.memo.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.memo,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = InkSecondary,
                                ),
                            )
                        }
                    }

                    // Reorder & Delete controls (full 48dp touch target IconButtons)
                    Row {
                        IconButton(
                            onClick = onMoveUp,
                            enabled = !isFirst,
                            modifier = Modifier.testTag("move_up_$index"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "위로 이동",
                                tint = if (isFirst) SubtleDivider else InkSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = onMoveDown,
                            enabled = !isLast,
                            modifier = Modifier.testTag("move_down_$index"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "아래로 이동",
                                tint = if (isLast) SubtleDivider else InkSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_item_$index"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "일정 삭제",
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = HairlineDivider)
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (item.estCost > 0L) "예상 ${FormatUtils.formatKRW(item.estCost)}" else "비용 미정",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = InkSecondary,
                            fontSize = 12.sp,
                        ),
                    )
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenGoogleMap(mapUrl) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "구글 지도 보기",
                            tint = MintDark,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "구글 지도 보기",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MintDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}
