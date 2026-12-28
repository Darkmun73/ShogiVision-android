package io.github.darkmun.shogivision.android.data.recognizer.litert

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.FileNames
import io.github.darkmun.shogivision.android.data.opencv.OpenCvTest
import io.github.darkmun.shogivision.android.data.readBytes
import io.github.darkmun.shogivision.android.data.toRawRgbImage
import io.github.darkmun.shogivision.android.di.ModelAssets
import io.github.darkmun.shogivision.android.domain.model.Direction
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.PieceType
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LiteRtPieceRecognizerTest: OpenCvTest() {

    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var pieceRecognizer: LiteRtPieceRecognizer

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, ModelAssets.PIECE_RECOGNIZER, CompiledModel.Options(Accelerator.CPU))
    }

    @After
    fun tearDown() {
        if (::pieceRecognizer.isInitialized) pieceRecognizer.close()
        compiledModel.close()
    }

    @Test
    fun recognizeBoard_boardWarpedOnImage_returnsExpectedPieces() = runTest {
        pieceRecognizer = LiteRtPieceRecognizer(
            compiledModel,
            "input",
            "output_0",
            "output_1",
            StandardTestDispatcher(testScheduler)
        )
        val boardImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_WARPED_PERSPECTIVE)
            .toRawRgbImage()
        val expectedPieces = MutableList(9) { MutableList<Piece?>(9) { null } }
        expectedPieces[0][0] = Piece(PieceType.GOLD, Direction.DOWN)
        expectedPieces[1][7] = Piece(PieceType.PAWN, Direction.DOWN)
        expectedPieces[3][3] = Piece(PieceType.BISHOP, Direction.DOWN)
        expectedPieces[5][2] = Piece(PieceType.LANCE, Direction.UP)
        expectedPieces[5][6] = Piece(PieceType.PAWN, Direction.UP)
        expectedPieces[6][4] = Piece(PieceType.SILVER, Direction.UP)
        expectedPieces[8][8] = Piece(PieceType.PAWN, Direction.UP)

        val recognizedPieces = pieceRecognizer.recognizeBoard(boardImage)

        Assert.assertEquals(expectedPieces, recognizedPieces)
    }
}
