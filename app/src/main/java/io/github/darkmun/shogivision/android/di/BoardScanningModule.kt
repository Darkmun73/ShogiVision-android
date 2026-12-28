package io.github.darkmun.shogivision.android.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.darkmun.shogivision.android.data.DefaultBoardScanner
import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloCornerDetector
import io.github.darkmun.shogivision.android.domain.BoardScanner

@Module
@InstallIn(SingletonComponent::class)
abstract class BoardScanningModule {
    @Binds
    abstract fun bindBoardScanner(implementation: DefaultBoardScanner): BoardScanner

    @Binds
    abstract fun bindCornerDetector(implementation: YoloCornerDetector): BoardCornerDetector
}