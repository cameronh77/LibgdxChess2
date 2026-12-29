package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.JourneyMove;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.Promotion;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.classic.Pawn;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;

/**
 * Passive lower-class king power: "Never Ending Journey".
 * Friendly pawns that reach the far rank do not promote. Instead they cycle back to an
 * empty tile on their own back row, and the weakest enemy piece (non-king) is removed
 * as payment for the cycle.
 */
public class NeverEndingJourneyPassive extends PassiveKingPower {

    public NeverEndingJourneyPassive(Piece king) {
        super(king, "Never Ending Journey");
    }

    @Override
    public String getIconPath() { return "kingPowers/never-ending-journey.png"; }

    @Override
    public String getDescription() { return "Pawns at the far rank cycle back to your back row instead of promoting, removing the weakest enemy piece."; }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean ignoreCheck) {
        if (!(piece instanceof Pawn)) return moves;
        if (piece.getIsBlack() != owner.getIsBlack()) return moves;
        if (piece.getIsBlack() != board.getWhiteToMove()) return moves;

        int landRow = piece.getIsBlack() ? board.boardY - 1 : 0;

        for (int i = moves.size() - 1; i >= 0; i--) {
            Move m = moves.get(i);
            if (!(m instanceof Promotion)) continue;

            int landCol = findLandingCol(piece, board, landRow);
            if (landCol == -1) {
                moves.remove(i);
                continue;
            }

            JourneyMove journey = new JourneyMove(piece, m.getNewX(), m.getNewY(), landCol, landRow, board);
            if (!ignoreCheck && board.checkEvaluator(journey)) {
                moves.remove(i);
            } else {
                moves.set(i, journey);
            }
        }

        return moves;
    }

    private int findLandingCol(Piece pawn, Board board, int landRow) {
        int col = pawn.getCol();
        if (board.getTiles().get(col).get(landRow).getPiece() == null) return col;
        for (int d = 1; d < board.boardX; d++) {
            int left = col - d, right = col + d;
            if (left >= 0 && board.getTiles().get(left).get(landRow).getPiece() == null) return left;
            if (right < board.boardX && board.getTiles().get(right).get(landRow).getPiece() == null) return right;
        }
        return -1;
    }
}
