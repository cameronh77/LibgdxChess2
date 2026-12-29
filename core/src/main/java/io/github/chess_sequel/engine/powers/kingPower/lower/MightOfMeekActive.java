package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.kingMoves.MeekMove;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.classic.Pawn;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;

import java.util.ArrayList;

/**
 * Active lower-class king power: "Might of the Meek".
 * When every non-king friendly piece is a Pawn, the player may promote one pawn
 * to a Queen in place. Reuses {@link MeekMove} for the actual board change.
 */
public class MightOfMeekActive extends ActiveKingPower {

    private final Piece king;

    public MightOfMeekActive(Piece king) {
        this.king = king;
        this.charges = -1;
    }

    @Override
    public String getName() { return "Might of the Meek"; }

    @Override
    public String getIconPath() { return "kingPowers/might-of-meek.png"; }

    @Override
    public String getDescription() { return "If all your pieces are Pawns, promote one to a Queen."; }

    @Override
    public boolean isAvailable() { return true; }

    @Override
    public boolean isAvailable(Board board) { return conditionMet(board); }

    private boolean conditionMet(Board board) {
        boolean hasPawn = false;
        for (Piece p : board.getPieces()) {
            if (p.getIsBlack() != king.getIsBlack()) continue;
            if (p == king) continue;
            if (!(p instanceof Pawn)) return false;
            hasPawn = true;
        }
        return hasPawn;
    }

    @Override
    public ArrayList<Move> generateMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();
        if (!conditionMet(board)) return moves;
        for (Piece p : board.getPieces()) {
            if (p.getIsBlack() != king.getIsBlack()) continue;
            if (p == king) continue;
            moves.add(new MeekMove(king, board, this, p));
        }
        return moves;
    }
}
