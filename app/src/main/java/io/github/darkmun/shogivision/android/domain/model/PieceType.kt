package io.github.darkmun.shogivision.android.domain.model

enum class PieceType {
    PAWN,
    LANCE,
    KNIGHT,
    SILVER,
    GOLD,
    BISHOP,
    ROOK,
    PROMOTED_PAWN,
    PROMOTED_LANCE,
    PROMOTED_KNIGHT,
    PROMOTED_SILVER,
    PROMOTED_BISHOP,
    PROMOTED_ROOK,
    KING;

    val isPromoted: Boolean
        get() = when (this) {
            PROMOTED_PAWN,
            PROMOTED_LANCE,
            PROMOTED_KNIGHT,
            PROMOTED_SILVER,
            PROMOTED_BISHOP,
            PROMOTED_ROOK -> true
            else -> false
        }
}