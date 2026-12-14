package com.ulrezaj.ozm_ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulrezaj.ozm_ai.di.AppContainer
import com.ulrezaj.ozm_ai.presentation.MainScreen
import com.ulrezaj.ozm_ai.presentation.MainViewModel
import com.ulrezaj.ozm_ai.ui.theme.OZMAITheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()

        setContent {
            OZMAITheme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(
                        appContainer.trainNetworkUseCase,
                        appContainer.recognizeDigitUseCase,
                        appContainer.imageLoaderDataSource,
                        appContainer.imageSaver,
                        appContainer.digitRepository
                    )
                )
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
