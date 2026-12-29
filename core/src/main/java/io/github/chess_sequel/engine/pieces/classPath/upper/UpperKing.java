package io.github.chess_sequel.engine.pieces.classPath.upper;

import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.classic.King;

public class UpperKing extends King {

    public UpperKing(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "upper-king", ChessClass.UPPER);
    }
}
