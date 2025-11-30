package com.drahanov.stockmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.hilt.navigation.compose.hiltViewModel
import com.drahanov.stockmanager.presentation.stocklist.StockListScreen
import com.drahanov.stockmanager.presentation.stocklist.StockListViewModel
import com.drahanov.stockmanager.ui.theme.StockManagerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StockManagerTheme {
                val viewModel: StockListViewModel = hiltViewModel()
                StockListScreen(
                    viewModel = viewModel,
                    modifier = androidx.compose.ui.Modifier.fillMaxSize()
                )
            }
        }
    }
}