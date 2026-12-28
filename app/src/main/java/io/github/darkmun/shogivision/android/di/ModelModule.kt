package io.github.darkmun.shogivision.android.di

import android.content.res.AssetManager
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloV8LiteRtSingleSeg
import io.github.darkmun.shogivision.android.data.recognizer.litert.LiteRtPieceRecognizer
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModelModule {

    @Provides
    @Singleton
    fun provideYoloBoardSegmenter(assetManager: AssetManager): YoloV8LiteRtSingleSeg =
        YoloV8LiteRtSingleSeg(
            model = createModel(assetManager, ModelAssets.BOARD_SEGMENTER)
        )

    @Provides
    @Singleton
    fun provideLiteRtPieceRecognizer(assetManager: AssetManager): LiteRtPieceRecognizer =
        LiteRtPieceRecognizer(
            model = createModel(assetManager, ModelAssets.PIECE_RECOGNIZER),
            inputNamePieces = "input",
            outputNamePieceType = "output_0",
            outputNamePieceDirection = "output_1",
        )

    private fun createModel(assetManager: AssetManager, fileName: String): CompiledModel =
        CompiledModel.create(
            assetManager,
            fileName,
            CompiledModel.Options(Accelerator.CPU)
        )
}