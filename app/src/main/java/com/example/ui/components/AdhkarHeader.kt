package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdhkarPeriod

@Composable
fun AdhkarHeroHeader(
    selectedPeriod: AdhkarPeriod,
    completedCount: Int,
    totalCount: Int,
    progressFraction: Float,
    hasAnyProgress: Boolean,
    onSelectPeriod: (AdhkarPeriod) -> Unit,
    onOpenDisplayOptions: () -> Unit,
    onRequestResetSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "session_progress"
    )
    val isMorning = selectedPeriod == AdhkarPeriod.MORNING

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(24.dp)
                ),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 176.dp)
            ) {
                Crossfade(
                    targetState = selectedPeriod,
                    label = "banner_crossfade",
                    modifier = Modifier.matchParentSize()
                ) { period ->
                    Image(
                        painter = painterResource(
                            id = if (period == AdhkarPeriod.MORNING) {
                                R.drawable.img_morning_banner
                            } else {
                                R.drawable.img_evening_banner
                            }
                        ),
                        contentDescription = stringResource(
                            if (period == AdhkarPeriod.MORNING) {
                                R.string.banner_morning_cd
                            } else {
                                R.string.banner_evening_cd
                            }
                        ),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Calm scrim ensuring crisp contrast over both morning and evening illustrations
                val scrimBrush = if (isMorning) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xE8FFFFFF),
                            Color(0xD6F4F9F6),
                            Color(0xF0FFFFFF)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC0E241B),
                            Color(0xBA143024),
                            Color(0xE60D1E17)
                        )
                    )
                }

                val headerContentColor = if (isMorning) {
                    Color(0xFF102A1F)
                } else {
                    Color(0xFFF3FAF6)
                }
                val headerSecondaryColor = if (isMorning) {
                    Color(0xFF3E5A4C)
                } else {
                    Color(0xFFCBE3D7)
                }
                val actionContainerColor = if (isMorning) {
                    Color(0xD9FFFFFF)
                } else {
                    Color(0x40FFFFFF)
                }

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(scrimBrush)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displayMedium,
                                color = headerContentColor
                            )
                            Text(
                                text = stringResource(
                                    if (isMorning) R.string.morning_subtitle else R.string.evening_subtitle
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = headerSecondaryColor
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasAnyProgress) {
                                IconButton(
                                    onClick = onRequestResetSession,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(actionContainerColor)
                                        .testTag("reset_session_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = stringResource(
                                            R.string.reset_session_cd,
                                            stringResource(
                                                if (isMorning) R.string.tab_morning else R.string.tab_evening
                                            )
                                        ),
                                        tint = headerContentColor
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenDisplayOptions,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(actionContainerColor)
                                    .testTag("display_options_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = stringResource(R.string.display_options_cd),
                                    tint = headerContentColor
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.progress_summary,
                                    completedCount,
                                    totalCount
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = headerContentColor
                            )
                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = headerSecondaryColor
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (isMorning) Color(0xFF1F6E4E) else Color(0xFF8BE0B9),
                            trackColor = if (isMorning) Color(0xFFD5E8DD) else Color(0x40FFFFFF),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        PeriodSegmentedControl(
            selectedPeriod = selectedPeriod,
            onSelectPeriod = onSelectPeriod
        )
    }
}

@Composable
fun PeriodSegmentedControl(
    selectedPeriod: AdhkarPeriod,
    onSelectPeriod: (AdhkarPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PeriodTabButton(
                label = stringResource(R.string.tab_morning),
                icon = Icons.Rounded.WbSunny,
                isSelected = selectedPeriod == AdhkarPeriod.MORNING,
                onClick = { onSelectPeriod(AdhkarPeriod.MORNING) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_morning")
            )
            PeriodTabButton(
                label = stringResource(R.string.tab_evening),
                icon = Icons.Rounded.NightsStay,
                isSelected = selectedPeriod == AdhkarPeriod.EVENING,
                onClick = { onSelectPeriod(AdhkarPeriod.EVENING) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_evening")
            )
        }
    }
}

@Composable
private fun PeriodTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
