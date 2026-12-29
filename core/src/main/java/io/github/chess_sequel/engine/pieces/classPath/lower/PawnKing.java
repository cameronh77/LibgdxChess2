package io.github.chess_sequel.engine.pieces.classPath.lower;

import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.classic.King;

public class PawnKing extends King {

    public PawnKing(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "pawn-king", ChessClass.LOWER);
    }
}
