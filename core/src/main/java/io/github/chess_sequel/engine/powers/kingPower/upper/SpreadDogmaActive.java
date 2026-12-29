package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.kingMoves.SpreadDogmaMove;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;
import io.github.chess_sequel.engine.powers.pieceAltering.AlterMovePower;
import io.github.chess_sequel.engine.powers.pieceAltering.ContagiousStuck;

import java.util.ArrayList;

/**
 * Apply Dogma (ContagiousStuck) to a targeted enemy piece. Pieces that already have
 * ContagiousStuck (even expired) cannot be targeted again — the power acts as a permanent flag.
 */
public class SpreadDogmaActive extends ActiveKingPower {

    private final Piece king;

    public SpreadDogmaActive(Piece king) {
        this.king = king;
        this.charges = -1;
    }

    @Override
    public String getName() { return "Spread Dogma"; }

    @Override
    public String getIconPath() { return "kingPowers/spread-dogma.png"; }

    @Override
    public String getDescription() { return "Apply Dogma to an enemy piece. It spreads to adjacent enemies each turn and cannot be reapplied."; }

    @Override
    public ArrayList<Move> generateMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();
        for (Piece p : board.getPieces()) {
            if (p.isBlack() == king.isBlack()) continue;
            if (p.getPieceType() == PieceType.KING) continue;
            if (hasDogma(p)) continue;
            moves.add(new SpreadDogmaMove(king, p, board, this));
        }
        return moves;
    }

    private boolean hasDogma(Piece p) {
        for (AlterMovePower amp : p.getAlterMovePowers()) {
            if (amp instanceof ContagiousStuck) return true;
        }
        return false;
    }
}
