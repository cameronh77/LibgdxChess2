package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.AlterLayoutBoard;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.powers.kingPower.PreKingPower;

public class FloodPrePower extends PreKingPower {

    @Override
    public void onMatchStart(Board board, Piece owner) {
        int backRow = owner.isBlack() ? board.boardY - 1 : 0;
        for (int c = 0; c < board.boardX; c++) {
            if (board.getTiles().get(c).get(backRow).getPiece() == null) {
                Piece pawn = PieceFactory.random(PieceType.PAWN, c, backRow, owner.isBlack());
                board.addToBoard(pawn);
                pawn.onStart(board);
            }
        }
    }

    @Override
    public void apply(AlterLayoutBoard board) {}

    @Override
    public String getName() { return "Flood"; }

    @Override
    public String getIconPath() { return "kingPowers/flood.png"; }

    @Override
    public String getDescription() { return "The backline is filled with random pawns at the start of each match."; }
}
