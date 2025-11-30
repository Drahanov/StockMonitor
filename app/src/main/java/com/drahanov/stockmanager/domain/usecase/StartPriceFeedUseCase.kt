package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.repository.StockRepository
import javax.inject.Inject

class StartPriceFeedUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke() {
        repository.startPriceFeed()
    }
}