package io.github.darkmun.shogivision.android.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.darkmun.shogivision.android.data.DefaultBoardReader
import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.data.recognizer.litert.LiteRtPieceRecognizer
import io.github.darkmun.shogivision.android.domain.BoardReader

@Module
@InstallIn(SingletonComponent::class)
abstract class BoardReadingModule {
    @Binds
    abstract fun bindBoardReader(implementation: DefaultBoardReader): BoardReader

    @Binds
    abstract fun bindPieceRecognizer(implementation: LiteRtPieceRecognizer): PieceRecognizer
}