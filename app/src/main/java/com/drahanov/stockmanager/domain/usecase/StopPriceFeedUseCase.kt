package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.repository.StockRepository
import javax.inject.Inject

class StopPriceFeedUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke() {
        repository.stopPriceFeed()
    }
}