package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Trip
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.SubtleDivider

private val CHECKLIST_CATEGORIES = listOf("필수", "의류/세면", "전자기기", "기타")

@Composable
fun ChecklistTabContent(
    trip: Trip,
    onAddChecklist: (String, String) -> Unit,
    onToggleChecklist: (String) -> Unit,
    onDeleteChecklist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val list = trip.checklist
    val doneCount = remember(list) { list.count { it.checked } }
    val pct = if (list.isNotEmpty()) ((doneCount.toFloat() / list.size) * 100f).toInt() else 0
    val animatedProgress by animateFloatAsState(
        targetValue = if (list.isNotEmpty()) doneCount.toFloat() / list.size else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "checklist_progress",
    )

    var selectedCategory by remember { mutableStateOf("필수") }
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Progress + Quick Add Card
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
                        text = "여행 준비물 체크리스트",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "$doneCount/${list.size} 완료 ($pct%)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MintDark,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SubtleDivider.copy(alpha = 0.65f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MintPrimary),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CHECKLIST_CATEGORIES.forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            color = if (active) MintLight else SoftGraySurface,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (active) MintPrimary else SubtleDivider),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedCategory = cat },
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) MintDark else InkSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "준비물 입력...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SubtleDivider,
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("checklist_input"),
                    )

                    Button(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onAddChecklist(selectedCategory, inputText)
                                inputText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = PureWhite),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                        modifier = Modifier.testTag("checklist_add_button"),
                    ) {
                        Text(
                            text = "추가",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Items list
        if (list.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Checklist,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "준비물을 추가해보세요",
                        style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted),
                    )
                }
            }
        } else {
            list.forEachIndexed { idx, item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleChecklist(item.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = item.checked,
                            onCheckedChange = { onToggleChecklist(item.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MintPrimary,
                                uncheckedColor = InkMuted,
                                checkmarkColor = PureWhite,
                            ),
                            modifier = Modifier.testTag("checklist_checkbox_$idx"),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Surface(
                            color = SoftGraySurface,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = InkSecondary,
                                    fontSize = 10.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (item.checked) InkMuted else InkPrimary,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { onDeleteChecklist(item.id) },
                            modifier = Modifier.testTag("delete_checklist_$idx"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "준비물 삭제",
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
