package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FormatUtils
import com.example.data.Trip
import com.example.ui.theme.BudgetOverRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.SyncGreen

@Composable
fun TripMateTopBar(
    trips: List<Trip>,
    activeTrip: Trip?,
    onSelectTrip: (String) -> Unit,
    onNewTripClick: () -> Unit,
    onInviteClick: () -> Unit,
    onBackupClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = PureWhite.copy(alpha = 0.96f),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MintPrimary, MintDark),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AirplanemodeActive,
                            contentDescription = "트립메이트 로고",
                            tint = PureWhite,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(45f),
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(modifier = Modifier.weight(1f, fill = false)) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { menuExpanded = true }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("trip_selector_button"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = activeTrip?.title ?: "트립메이트",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 180.dp),
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "여행 선택",
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = PureWhite,
                        ) {
                            trips.forEach { trip ->
                                val selected = trip.id == activeTrip?.id
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = trip.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) MintDark else InkPrimary,
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (selected) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "선택됨",
                                                    tint = MintPrimary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onSelectTrip(trip.id)
                                    },
                                )
                            }
                            HorizontalDivider(color = HairlineDivider)
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddCircleOutline,
                                            contentDescription = null,
                                            tint = MintDark,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "새 여행 만들기",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = MintDark,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                },
                                onClick = {
                                    menuExpanded = false
                                    onNewTripClick()
                                },
                            )
                        }
                    }

                    IconButton(
                        onClick = onNewTripClick,
                        modifier = Modifier.testTag("new_trip_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = "새 여행 만들기",
                            tint = InkSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MintLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onInviteClick)
                            .testTag("invite_share_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = "초대 및 공유",
                                tint = MintDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "초대",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MintDark,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    IconButton(
                        onClick = onBackupClick,
                        modifier = Modifier.testTag("backup_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "백업 및 내보내기",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = SubtleDivider)
        }
    }
}

@Composable
fun HeroSummaryCard(
    trip: Trip,
    modifier: Modifier = Modifier,
) {
    val totalSpent = remember(trip.expenses) { trip.expenses.sumOf { it.krwAmount } }
    val budget = trip.budget
    val rawRatio = if (budget > 0L) (totalSpent.toFloat() / budget.toFloat()) else 0f
    val pctInt = if (budget > 0L) (rawRatio * 100f).toInt().coerceAtMost(999) else 0
    val animatedProgress by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "budget_progress",
    )
    val overBudget = budget > 0L && totalSpent > budget
    val dday = remember(trip.startDate) { FormatUtils.getDDay(trip.startDate) }
    val bannerRes = remember(trip.id, trip.destination) {
        if (trip.destination.contains("오사카") || trip.id.contains("osaka")) {
            R.drawable.img_osaka_banner
        } else {
            R.drawable.img_travel_banner
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            ) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = "${trip.destination} 여행 배너",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(148.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Black.copy(alpha = 0.62f),
                                ),
                            ),
                        ),
                )

                // Top status badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (dday.isNotEmpty()) {
                            Surface(
                                color = MintPrimary,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = dday,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PureWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MintLight,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = trip.destination,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                    ),
                                )
                            }
                        }
                    }

                    // Local Storage indicator
                    Surface(
                        color = Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SyncGreen),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "로컬 저장",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = InkDark,
                                    fontSize = 10.sp,
                                ),
                            )
                        }
                    }
                }

                // Bottom trip title & metadata on banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = trip.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${trip.startDate} ~ ${trip.endDate}  ·  동행 ${trip.members.size}명 (${trip.members.joinToString(", ")})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PureWhite.copy(alpha = 0.90f),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Budget summary footer strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftGraySurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "총 지출",
                            style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatKRW(totalSpent),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (overBudget) BudgetOverRed else InkDark,
                            ),
                        )
                    }
                    Text(
                        text = if (overBudget) "예산 초과 · ${pctInt}%" else "${pctInt.coerceAtMost(100)}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (overBudget) BudgetOverRed else MintDark,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SubtleDivider),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (overBudget) BudgetOverRed else MintPrimary),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "예산 ${FormatUtils.formatKRW(budget)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = InkSecondary,
                            fontSize = 11.sp,
                        ),
                    )
                    val remaining = budget - totalSpent
                    Text(
                        text = if (remaining >= 0) "남은 예산 ${FormatUtils.formatKRW(remaining)}" else "초과 ${FormatUtils.formatKRW(-remaining)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (remaining >= 0) InkSecondary else BudgetOverRed,
                            fontSize = 11.sp,
                        ),
                    )
                }
            }
        }
    }
}
