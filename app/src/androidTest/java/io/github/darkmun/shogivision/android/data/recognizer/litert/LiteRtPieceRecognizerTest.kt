package io.github.darkmun.shogivision.android.data.recognizer.litert

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.FileNames
import io.github.darkmun.shogivision.android.data.readBytes
import io.github.darkmun.shogivision.android.data.toRawRgbImage
import io.github.darkmun.shogivision.android.domain.model.Direction
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.PieceType
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader

@RunWith(AndroidJUnit4::class)
class LiteRtPieceRecognizerTest {

    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var pieceRecognizer: LiteRtPieceRecognizer

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, FileNames.PIECE_RECOGNIZER_MODEL, CompiledModel.Options(Accelerator.CPU))
        pieceRecognizer = LiteRtPieceRecognizer(compiledModel, "input", "output_0", "output_1")
    }

    @After
    fun tearDown() {
        compiledModel.close()
        pieceRecognizer.close()
    }

    @Test
    fun recognizeBoard_boardWarpedOnImage_returnsExpectedPieces() {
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

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}