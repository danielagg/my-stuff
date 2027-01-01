package com.tracker.features.groceries.domain

import com.tracker.core.time.Clock

interface GroceryDependenciesProvider {
    val groceryRepository: GroceryRepository
    val clock: Clock
}
