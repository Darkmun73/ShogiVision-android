package io.github.darkmun.shogivision.android.ui.scanner.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.Direction
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.PieceType
import io.github.darkmun.shogivision.android.ui.scanner.ShogiBoardDefaults
import io.github.darkmun.shogivision.android.ui.theme.BoardColors
import io.github.darkmun.shogivision.android.ui.theme.ShogiVisionAndroidTheme

@Composable
private fun BoardCanvas(board: Board, modifier: Modifier = Modifier) {
    val boardColors = ShogiVisionAndroidTheme.boardColors
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .aspectRatio(ShogiBoardDefaults.BoardAspectRatio)
    ) {
        drawBoardBorder(boardColors)
        drawBoardSquaresWithPieces(board, boardColors, textMeasurer)
    }
}

private fun DrawScope.drawBoardBorder(colors: BoardColors) {
    val borderStrokeWidth = (size.minDimension * 0.01f).coerceAtLeast(1.5f)
    drawRect(
        color = colors.squaresBorder,
        size = size,
        style = Stroke(
            width = borderStrokeWidth
        )
    )
}

private fun DrawScope.drawBoardSquaresWithPieces(
    board: Board,
    colors: BoardColors,
    textMeasurer: TextMeasurer
) {
    val squareWidth = size.width / board.columnsCount
    val squareHeight = size.height / board.rowsCount
    val squareSize = Size(squareWidth, squareHeight)
    val pieceSize = Size(squareWidth * 0.8f, squareHeight * 0.8f)
    val gridStrokeWidth = (squareWidth * 0.05f).coerceAtLeast(1f)
    for (row in 1..board.rowsCount) {
        for (column in 1..board.columnsCount) {
            val squareTopLeft = Offset(
                x = (column-1) * squareWidth,
                y = (row-1) * squareHeight
            )
            val pieceCenter = Offset(
                x = squareTopLeft.x + squareWidth * 0.5f,
                y = squareTopLeft.y + squareHeight * 0.5f
            )
            drawRect(
                color = colors.squaresBorder,
                topLeft = squareTopLeft,
                size = squareSize,
                style = Stroke(
                    width = gridStrokeWidth
                )
            )
            board.getPiece(column, row)?.let {
                drawPiece(
                    textMeasurer = textMeasurer,
                    kanji = it.type.toKanji(),
                    pieceBorderColor = colors.pieceBorder,
                    pieceKanjiColor =
                        if (it.type.isPromoted) colors.promotedPieceKanji else colors.pieceKanji,
                    center = pieceCenter,
                    size = pieceSize,
                    rotationDegrees =
                        if (it.direction == Direction.UP) 0f else 180f
                )
            }
        }
    }
}

private fun DrawScope.drawPiece(
    textMeasurer: TextMeasurer,
    kanji: String,
    pieceBorderColor: Color,
    pieceKanjiColor: Color,
    center: Offset,
    size: Size,
    rotationDegrees: Float
) {
    val w = size.width
    val h = size.height

    val piecePath = Path().apply {
        moveTo(w * 0.50f, 0f)
        lineTo(w * 0.86f, h * 0.18f)
        lineTo(w * 0.96f, h)
        lineTo(w * 0.04f, h)
        lineTo(w * 0.14f, h * 0.18f)
        close()
    }

    val kanjiSize = (h * 0.52f).toSp()
    val textLayoutResult = textMeasurer.measure(
        text = kanji,
        style = TextStyle(
            fontSize = kanjiSize,
            fontWeight = FontWeight.Medium,
            color = pieceKanjiColor
        )
    )

    val pieceStrokeWidth = (w * 0.06f).coerceAtLeast(1f)
    rotate(rotationDegrees, pivot = center) {
        translate(
            left = center.x - (w / 2f),
            top = center.y - (h / 2f),
        ) {
            drawPath(
                path = piecePath,
                color = pieceBorderColor,
                style = Stroke(
                    width = pieceStrokeWidth,
                    join = StrokeJoin.Round
                ),
            )

            val textOffset = Offset(
                x = (w - textLayoutResult.size.width) / 2f,
                y = (h - textLayoutResult.size.height) * 0.58f
            )
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = textOffset
            )
        }
    }
}

private fun PieceType.toKanji(): String {
    return when (this) {
        PieceType.PAWN -> "歩"
        PieceType.LANCE -> "香"
        PieceType.KNIGHT -> "桂"
        PieceType.SILVER -> "銀"
        PieceType.GOLD -> "金"
        PieceType.BISHOP -> "角"
        PieceType.ROOK -> "飛"
        PieceType.PROMOTED_PAWN -> "と"
        PieceType.PROMOTED_LANCE -> "杏"
        PieceType.PROMOTED_KNIGHT -> "圭"
        PieceType.PROMOTED_SILVER -> "全"
        PieceType.PROMOTED_BISHOP -> "馬"
        PieceType.PROMOTED_ROOK -> "竜"
        PieceType.KING -> "玉"
    }
}

@Preview(
    showBackground = true
)
@Composable
fun BoardCanvasPreview() {
    ShogiVisionAndroidTheme {
        BoardCanvas(
            board = BoardExample,
            modifier = Modifier
                .padding(20.dp)
                .fillMaxSize()
        )
    }
}

private val BoardExample = Board(List(9) { List(9) { null } }).apply {
    //pawns
    for (file in 1..9) {
        setPiece(file, 3, Piece(PieceType.PAWN, Direction.DOWN))
        setPiece(file, 7, Piece(PieceType.PAWN, Direction.UP))
    }

    //rooks and bishops
    setPiece(2, 2, Piece(PieceType.ROOK, Direction.DOWN))
    setPiece(8, 2, Piece(PieceType.BISHOP, Direction.DOWN))
    setPiece(2, 8, Piece(PieceType.BISHOP, Direction.UP))
    setPiece(8, 8, Piece(PieceType.ROOK, Direction.UP))

    //other pieces
    val backRank = listOf(
        PieceType.LANCE,  // file = 1
        PieceType.KNIGHT, // file = 2
        PieceType.SILVER, // file = 3
        PieceType.GOLD,   // file = 4
        PieceType.KING,   // file = 5
        PieceType.GOLD,   // file = 6
        PieceType.SILVER, // file = 7
        PieceType.KNIGHT, // file = 8
        PieceType.LANCE   // file = 9
    )
    backRank.forEachIndexed { index, type ->
        val file = index + 1
        setPiece(file, 1, Piece(type, Direction.DOWN))
        setPiece(file, 9, Piece(type, Direction.UP))
    }
}