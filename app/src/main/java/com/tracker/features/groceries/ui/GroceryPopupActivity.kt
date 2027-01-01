package com.tracker.features.groceries.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.features.groceries.domain.GroceryDependenciesProvider

class GroceryPopupActivity : ComponentActivity() {

    private var groceriesViewModel: GroceriesViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val provider = application as? GroceryDependenciesProvider
        if (provider == null) {
            finish()
            return
        }

        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GroceriesViewModel(
                        repository = provider.groceryRepository,
                        clock = provider.clock
                    ) as T
                }
            }
        )[GroceriesViewModel::class.java]
        groceriesViewModel = viewModel

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            GroceryStoreDialog(
                uiState = uiState,
                onAddItem = viewModel::addItem,
                onToggleItem = viewModel::toggleItem,
                onDeleteItem = viewModel::deleteItem,
                onClearChecked = viewModel::clearChecked,
                onReorder = viewModel::reorder,
                onDismiss = { finish() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        groceriesViewModel?.refreshDate()
    }
}
