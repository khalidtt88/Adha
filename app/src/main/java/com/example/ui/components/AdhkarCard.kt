package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdhkarEntity
import com.example.data.DisplaySettings
import com.example.ui.theme.ArabicCardTextStyle
import com.example.ui.theme.CompletedCardDark
import com.example.ui.theme.CompletedCardLight

@Composable
fun AdhkarCard(
    item: AdhkarEntity,
    displaySettings: DisplaySettings,
    isSelectedForDetail: Boolean,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onOpenFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val completedSurface = if (isDark) CompletedCardDark else CompletedCardLight

    val cardColor by animateColorAsState(
        targetValue = if (item.isCompleted) completedSurface else MaterialTheme.colorScheme.surface,
        label = "card_surface_color"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelectedForDetail -> MaterialTheme.colorScheme.primary
            item.isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "card_border_color"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (isSelectedForDetail) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onOpenFocus)
            .testTag("card_${item.id}"),
        color = cardColor,
        tonalElevation = if (item.isCompleted) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Title, Reference badge, and optional individual Reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AnimatedVisibility(visible = item.remainingCount < item.targetCount) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("reset_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.reset_item_cd, item.title),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenFocus,
                        modifier = Modifier.testTag("focus_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = stringResource(R.string.open_focus_cd, item.title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Classical Arabic Text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (item.isCompleted) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = item.arabicText,
                    style = ArabicCardTextStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Optional Transliteration & Translation
            AnimatedVisibility(visible = displaySettings.showTransliteration) {
                Text(
                    text = item.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = displaySettings.showTranslation) {
                Text(
                    text = item.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
            }

            // Footer Row: Remaining text + Tactile Circular Countdown Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (item.isCompleted) {
                            stringResource(R.string.completed_label)
                        } else {
                            stringResource(
                                R.string.remaining_of_target,
                                item.remainingCount,
                                item.targetCount
                            )
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (item.isCompleted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = stringResource(
                            if (item.isCompleted) R.string.all_completed_title else R.string.tap_to_count
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                TactileCountdownButton(
                    remainingCount = item.remainingCount,
                    targetCount = item.targetCount,
                    progressFraction = item.progressFraction,
                    hapticEnabled = displaySettings.hapticFeedbackEnabled,
                    onTap = onDecrement,
                    size = 68.dp,
                    modifier = Modifier.testTag("counter_${item.id}")
                )
            }
        }
    }
}

@Composable
fun TactileCountdownButton(
    remainingCount: Int,
    targetCount: Int,
    progressFraction: Float,
    hapticEnabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    isLargePad: Boolean = false
) {
    val isCompleted = remainingCount <= 0
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isCompleted) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "counter_press_scale"
    )

    val animatedSweep by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "counter_arc_sweep"
    )

    val fillColor by animateColorAsState(
        targetValue = if (isCompleted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        label = "counter_fill_color"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isCompleted) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
        label = "counter_text_color"
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val activeRingColor = MaterialTheme.colorScheme.primary

    val accessibilityLabel = if (isCompleted) {
        stringResource(R.string.completed_label)
    } else {
        stringResource(R.string.remaining_of_target, remainingCount, targetCount)
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(fillColor)
            .clickable(
                enabled = !isCompleted,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = {
                    if (hapticEnabled) {
                        val feedback = if (remainingCount == 1) {
                            HapticFeedbackType.LongPress
                        } else {
                            HapticFeedbackType.TextHandleMove
                        }
                        haptic.performHapticFeedback(feedback)
                    }
                    onTap()
                }
            )
            .semantics { contentDescription = accessibilityLabel },
        contentAlignment = Alignment.Center
    ) {
        val strokePx = if (isLargePad) 7.dp else 4.5.dp
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val stroke = Stroke(width = strokePx.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            if (animatedSweep > 0f) {
                drawArc(
                    color = if (isCompleted) contentColor.copy(alpha = 0.35f) else activeRingColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    style = stroke
                )
            }
        }

        AnimatedContent(
            targetState = isCompleted,
            transitionSpec = {
                (fadeIn() + scaleIn(initialScale = 0.8f)) togetherWith
                    (fadeOut() + scaleOut(targetScale = 0.8f))
            },
            label = "counter_digit_or_check"
        ) { done ->
            if (done) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = stringResource(R.string.completed_check_cd),
                    tint = contentColor,
                    modifier = Modifier.size(if (isLargePad) 48.dp else 28.dp)
                )
            } else {
                Text(
                    text = remainingCount.toString(),
                    style = if (isLargePad) {
                        MaterialTheme.typography.displayMedium.copy(
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    } else {
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    },
                    color = contentColor
                )
            }
        }
    }
}
