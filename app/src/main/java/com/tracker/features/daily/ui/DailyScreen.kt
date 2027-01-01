package com.tracker.features.daily.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.components.MinimalEmptyState
import com.tracker.core.designsystem.components.draggableItemContainer
import com.tracker.core.designsystem.components.rememberDragReorderState
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.features.groceries.ui.GroceriesViewModel
import com.tracker.features.groceries.ui.GroceryBannerCard
import com.tracker.features.groceries.ui.GroceryStoreDialog

@Composable
fun DailyScreen(
    viewModel: DailyViewModel,
    groceriesViewModel: GroceriesViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val groceriesState by groceriesViewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel, groceriesViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
                groceriesViewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showGroceryDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyTaskItemUi?>(null) }
    val localTasks = remember { mutableStateListOf<DailyTaskItemUi>() }
    val listState = rememberLazyListState()
    val dragState = rememberDragReorderState(
        listState = listState,
        onMove = { from, to ->
            if (from in localTasks.indices && to in localTasks.indices) {
                localTasks.add(to, localTasks.removeAt(from))
            }
        },
        onDragEnd = { viewModel.reorder(localTasks.map { it.id }) }
    )

    LaunchedEffect(uiState.tasks, dragState.draggedKey) {
        if (dragState.draggedKey == null) {
            localTasks.clear()
            localTasks.addAll(uiState.tasks)
        }
    }

    Column(modifier = modifier.fillMaxSize().background(TrackerColors.Background)) {
        DailyHeader(uiState = uiState, onAddClick = { showAddDialog = true })
        MinimalDivider()

        GroceryBannerCard(
            uiState = groceriesState,
            onOpenStoreClick = { showGroceryDialog = true }
        )
        MinimalDivider()

        if (localTasks.isEmpty()) {
            MinimalEmptyState(
                title = "No daily tasks",
                subtitle = "Tap + to add tasks that reset every day"
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = TrackerSpacing.Xl)
            ) {
                itemsIndexed(items = localTasks, key = { _, item -> item.id }) { index, item ->
                    Column(modifier = Modifier.draggableItemContainer(item.id, dragState)) {
                        DailyTaskRow(
                            item = item,
                            index = index,
                            dragState = dragState,
                            onToggle = { viewModel.toggleTask(item.id) },
                            onEdit = { editingTask = item }
                        )
                        MinimalDivider(modifier = Modifier.padding(horizontal = TrackerSpacing.Md))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        DailyTaskDialog(
            editingTask = null,
            onDismiss = { showAddDialog = false },
            onSave = { viewModel.addTask(it); showAddDialog = false }
        )
    }

    editingTask?.let { task ->
        DailyTaskDialog(
            editingTask = task,
            onDismiss = { editingTask = null },
            onSave = { viewModel.updateTitle(task.id, it); editingTask = null },
            onDelete = { viewModel.deleteTask(task.id); editingTask = null }
        )
    }

    if (showGroceryDialog) {
        GroceryStoreDialog(
            uiState = groceriesState,
            onAddItem = groceriesViewModel::addItem,
            onToggleItem = groceriesViewModel::toggleItem,
            onDeleteItem = groceriesViewModel::deleteItem,
            onClearChecked = groceriesViewModel::clearChecked,
            onReorder = groceriesViewModel::reorder,
            onDismiss = { showGroceryDialog = false }
        )
    }
}
