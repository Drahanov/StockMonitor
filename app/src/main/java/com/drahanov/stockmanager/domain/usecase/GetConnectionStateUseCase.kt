package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConnectionStateUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke(): Flow<ConnectionState> {
        return repository.observeConnectionState()
    }
}