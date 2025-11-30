package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.model.StockItem
import com.drahanov.stockmanager.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveStockPricesUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke(): Flow<List<StockItem>> {
        return repository.observeStockPrices()
    }
}
