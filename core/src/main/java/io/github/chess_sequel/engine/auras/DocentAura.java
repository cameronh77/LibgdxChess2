package io.github.chess_sequel.engine.auras;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.Piece;

import java.util.ArrayList;

/**
 * Board-level aura placed by {@link io.github.chess_sequel.engine.pieces.war.strategy.Docent}.
 * Grants all OTHER friendly pieces the ability to teleport to any empty square cardinally adjacent
 * to the Docent (Cross-Reference: N/S/E/W only, no diagonals). The destination is ignored if
 * it is occupied by any piece.
 */
public class DocentAura extends Aura {

    public DocentAura(Piece docent) {
        super(docent, "docentAura");
    }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean isCheck) {
        if (owner == null || piece == owner) return moves;
        if (piece.isBlack() != owner.isBlack()) return moves;
        if (piece.isBlack() != board.getWhiteToMove()) return moves;

        int dc = owner.getCol();
        int dr = owner.getRow();
        int[][] cardinals = {{dc, dr + 1}, {dc, dr - 1}, {dc + 1, dr}, {dc - 1, dr}};

        for (int[] dest : cardinals) {
            int tc = dest[0], tr = dest[1];
            if (tc < 0 || tc >= board.boardX || tr < 0 || tr >= board.boardY) continue;
            if (board.getTiles().get(tc).get(tr).getPiece() != null) continue;

            boolean alreadyPresent = false;
            for (Move m : moves) {
                if (m.getNewX() == tc && m.getNewY() == tr) { alreadyPresent = true; break; }
            }
            if (!alreadyPresent) {
                moves.add(new Move(piece, tc, tr, board));
            }
        }

        return moves;
    }
}
