package com.ulrezaj.ozm_ai.di

import android.content.Context
import com.ulrezaj.ozm_ai.data.datasource.ImageLoaderDataSource
import com.ulrezaj.ozm_ai.data.repository.DigitRepositoryImpl
import com.ulrezaj.ozm_ai.data.saver.ImageSaver
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import com.ulrezaj.ozm_ai.domain.usecase.RecognizeDigitUseCase
import com.ulrezaj.ozm_ai.domain.usecase.TrainNetworkUseCase

class AppContainer(context: Context) {
    val digitRepository: DigitRepository by lazy {
        DigitRepositoryImpl(context)
    }

    val imageLoaderDataSource: ImageLoaderDataSource by lazy {
        ImageLoaderDataSource(context)
    }

    val imageSaver: ImageSaver by lazy {
        ImageSaver()
    }

    val trainNetworkUseCase: TrainNetworkUseCase by lazy {
        TrainNetworkUseCase(digitRepository)
    }

    val recognizeDigitUseCase: RecognizeDigitUseCase by lazy {
        RecognizeDigitUseCase(digitRepository)
    }
}
