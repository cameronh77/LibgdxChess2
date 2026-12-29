package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.kingMoves.HostileTakeoverMove;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * If you control more pieces than your opponent, possess one random non-king enemy piece —
 * it joins your side permanently. Auto-executes; no board-click required.
 */
public class HostileTakeoverActive extends ActiveKingPower {

    private final Piece king;
    private static final Random RNG = new Random();

    public HostileTakeoverActive(Piece king) {
        this.king = king;
        this.charges = -1;
    }

    @Override
    public String getName() { return "Hostile Takeover"; }

    @Override
    public String getIconPath() { return "kingPowers/hostile-takeover.png"; }

    @Override
    public String getDescription() { return "If you control more pieces than your opponent, possess one random enemy piece."; }

    @Override
    public boolean isAvailable(Board board) {
        int myCount = 0, oppCount = 0;
        for (Piece p : board.getPieces()) {
            if (p.getPieceType() == PieceType.KING) continue;
            if (p.isBlack() == king.isBlack()) myCount++;
            else oppCount++;
        }
        return myCount > oppCount;
    }

    @Override
    public ArrayList<Move> generateMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();
        if (!isAvailable(board)) return moves;

        List<Piece> enemies = new ArrayList<>();
        for (Piece p : board.getPieces()) {
            if (p.isBlack() != king.isBlack() && p.getPieceType() != PieceType.KING) {
                enemies.add(p);
            }
        }
        if (enemies.isEmpty()) return moves;

        Collections.shuffle(enemies, RNG);
        moves.add(new HostileTakeoverMove(king, enemies.get(0), board, this));
        return moves;
    }
}
