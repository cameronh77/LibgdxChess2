package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.location.board.AlterLayoutBoard;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.location.board.MatchBoard;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.classic.Queen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Archives faction — queen slot.
 *
 * Moves like a queen. Additionally, once per turn can teleport to any square within
 * Chebyshev distance N, where N equals the number of scrolls collected this battle
 * (via {@link ScrollPiece}). Teleport ignores all
 * pieces in between. Range starts at 0 and grows each time a scroll is collected.
 */
public class Atlas extends Queen {

    public Atlas(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "atlas", ChessClass.STRATEGY);
    }

    @Override
    public String getDescription() {
        return "Moves like a queen. Can also teleport up to N squares (Chebyshev) where N is the number of scrolls collected this battle.";
    }

    @Override
    public ArrayList<Move> generateBaseMoves(Board board, Boolean ignoreCheck) {
        if (board instanceof AlterLayoutBoard) return generateAlterLayoutMoves(board);

        // Collect queen moves without internal check filter; we filter once at the end
        ArrayList<Move> moves = new ArrayList<>(super.generateBaseMoves(board, true));

        if (isBlack == board.getWhiteToMove() && board instanceof MatchBoard) {
            int range = ((MatchBoard) board).getScrollsCollected();
            if (range > 0) {
                Set<String> existing = new HashSet<>();
                for (Move m : moves) existing.add(m.getNewX() + "," + m.getNewY());

                for (int dc = -range; dc <= range; dc++) {
                    for (int dr = -range; dr <= range; dr++) {
                        if (dc == 0 && dr == 0) continue;
                        int nc = col + dc, nr = row + dr;
                        if (nc < 0 || nc >= board.boardX || nr < 0 || nr >= board.boardY) continue;
                        Piece at = board.getTiles().get(nc).get(nr).getPiece();
                        if (at != null && at.isBlack() == isBlack) continue;
                        String key = nc + "," + nr;
                        if (!existing.contains(key)) {
                            existing.add(key);
                            moves.add(new Move(this, nc, nr, board));
                        }
                    }
                }
            }
        }

        if (!ignoreCheck) {
            ArrayList<Move> safe = new ArrayList<>();
            for (Move m : moves) {
                if (!board.checkEvaluator(m)) safe.add(m);
            }
            return safe;
        }

        return moves;
    }
}
