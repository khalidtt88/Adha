package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdhkarEntity
import com.example.data.AdhkarPeriod
import com.example.ui.components.AdhkarCard
import com.example.ui.components.AdhkarHeroHeader
import com.example.ui.components.DisplayOptionsSheetContent
import com.example.ui.components.FocusRecitationContent
import com.example.ui.components.ResetSessionConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhkarScreen(
    viewModel: AdhkarViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDisplayOptions by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpandedLayout = maxWidth >= 840.dp

            if (isExpandedLayout) {
                // Canonical List-Detail layout for tablets and foldables
                val detailItem = uiState.focusedItem ?: uiState.activeItems.firstOrNull()
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    AdhkarListPane(
                        uiState = uiState,
                        selectedDetailId = detailItem?.id,
                        onSelectPeriod = viewModel::selectPeriod,
                        onDecrement = viewModel::decrementCounter,
                        onResetItem = viewModel::resetItem,
                        onOpenFocus = viewModel::openFocusMode,
                        onOpenDisplayOptions = { showDisplayOptions = true },
                        onRequestResetSession = { showResetConfirm = true },
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    )

                    if (detailItem != null) {
                        val currentIndex = uiState.activeItems.indexOfFirst { it.id == detailItem.id }
                            .coerceAtLeast(0)
                        Surface(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(26.dp)
                                ),
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            FocusRecitationContent(
                                item = detailItem,
                                currentIndex = currentIndex,
                                totalCount = uiState.activeItems.size,
                                displaySettings = uiState.displaySettings,
                                showCloseButton = false,
                                onDecrement = { viewModel.decrementCounter(detailItem.id) },
                                onReset = { viewModel.resetItem(detailItem.id) },
                                onPrevious = {
                                    if (uiState.focusedAdhkarId == null) {
                                        viewModel.openFocusMode(detailItem.id)
                                    }
                                    viewModel.navigateFocus(-1)
                                },
                                onNext = {
                                    if (uiState.focusedAdhkarId == null) {
                                        viewModel.openFocusMode(detailItem.id)
                                    }
                                    viewModel.navigateFocus(1)
                                },
                                onClose = viewModel::closeFocusMode,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            } else {
                // Mobile / Medium centered fluid layout
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AdhkarListPane(
                        uiState = uiState,
                        selectedDetailId = null,
                        onSelectPeriod = viewModel::selectPeriod,
                        onDecrement = viewModel::decrementCounter,
                        onResetItem = viewModel::resetItem,
                        onOpenFocus = viewModel::openFocusMode,
                        onOpenDisplayOptions = { showDisplayOptions = true },
                        onRequestResetSession = { showResetConfirm = true },
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    )
                }

                // Focused Recitation Bottom Sheet for mobile/medium
                val focusedItem = uiState.focusedItem
                if (focusedItem != null) {
                    BackHandler {
                        viewModel.closeFocusMode()
                    }
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    val currentIndex = uiState.activeItems.indexOfFirst { it.id == focusedItem.id }
                        .coerceAtLeast(0)
                    ModalBottomSheet(
                        onDismissRequest = viewModel::closeFocusMode,
                        sheetState = sheetState,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        FocusRecitationContent(
                            item = focusedItem,
                            currentIndex = currentIndex,
                            totalCount = uiState.activeItems.size,
                            displaySettings = uiState.displaySettings,
                            showCloseButton = true,
                            onDecrement = { viewModel.decrementCounter(focusedItem.id) },
                            onReset = { viewModel.resetItem(focusedItem.id) },
                            onPrevious = { viewModel.navigateFocus(-1) },
                            onNext = { viewModel.navigateFocus(1) },
                            onClose = viewModel::closeFocusMode
                        )
                    }
                }
            }
        }
    }

    if (showDisplayOptions) {
        ModalBottomSheet(
            onDismissRequest = { showDisplayOptions = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DisplayOptionsSheetContent(
                settings = uiState.displaySettings,
                onToggleTransliteration = viewModel::setShowTransliteration,
                onToggleTranslation = viewModel::setShowTranslation,
                onToggleHaptics = viewModel::setHapticFeedback
            )
        }
    }

    if (showResetConfirm) {
        ResetSessionConfirmDialog(
            period = uiState.selectedPeriod,
            onConfirm = {
                viewModel.resetSelectedPeriod()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun AdhkarListPane(
    uiState: AdhkarUiState,
    selectedDetailId: String?,
    onSelectPeriod: (AdhkarPeriod) -> Unit,
    onDecrement: (String) -> Unit,
    onResetItem: (String) -> Unit,
    onOpenFocus: (String) -> Unit,
    onOpenDisplayOptions: () -> Unit,
    onRequestResetSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allCompleted = uiState.activeItems.isNotEmpty() &&
        uiState.completedItemsCount == uiState.totalItemsCount

    LazyColumn(
        modifier = modifier.testTag("adhkar_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hero_header") {
            AdhkarHeroHeader(
                selectedPeriod = uiState.selectedPeriod,
                completedCount = uiState.completedItemsCount,
                totalCount = uiState.totalItemsCount,
                progressFraction = uiState.sessionProgressFraction,
                hasAnyProgress = uiState.hasAnyProgressInActivePeriod,
                onSelectPeriod = onSelectPeriod,
                onOpenDisplayOptions = onOpenDisplayOptions,
                onRequestResetSession = onRequestResetSession
            )
        }

        item(key = "session_complete_banner") {
            AnimatedVisibility(visible = allCompleted) {
                SessionCompleteBanner(onResetSession = onRequestResetSession)
            }
        }

        items(
            items = uiState.activeItems,
            key = { it.id }
        ) { item: AdhkarEntity ->
            AdhkarCard(
                item = item,
                displaySettings = uiState.displaySettings,
                isSelectedForDetail = item.id == selectedDetailId,
                onDecrement = { onDecrement(item.id) },
                onReset = { onResetItem(item.id) },
                onOpenFocus = { onOpenFocus(item.id) }
            )
        }
    }
}

@Composable
private fun SessionCompleteBanner(
    onResetSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("session_complete_banner"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.all_completed_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.all_completed_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            TextButton(onClick = onResetSession) {
                Text(stringResource(R.string.action_reset))
            }
        }
    }
}
