package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.Promotion;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.classic.Pawn;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;

/**
 * Passive lower-class king power: "Eyes on the Front of Your Head".
 * Friendly pawns may capture the piece directly in front of them (the tile
 * a pawn would normally only move through, not capture onto).
 */
public class EyesOnFrontPassive extends PassiveKingPower {

    public EyesOnFrontPassive(Piece king) {
        super(king, "Eyes on the Front");
    }

    @Override
    public String getIconPath() { return "kingPowers/eyes-on-front.png"; }

    @Override
    public String getDescription() { return "Your Pawns can capture the piece directly in front of them."; }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean ignoreCheck) {
        if (!(piece instanceof Pawn)) return moves;
        if (piece.getIsBlack() != owner.getIsBlack()) return moves;
        if (piece.getIsBlack() != board.getWhiteToMove()) return moves;

        int col = piece.getCol();
        int row = piece.getRow();
        int offset = piece.getIsBlack() ? -1 : 1;
        int targetRow = row + offset;

        if (targetRow < 0 || targetRow >= board.boardY) return moves;

        Piece target = board.getTiles().get(col).get(targetRow).getPiece();
        if (target == null || target.getIsBlack() == piece.getIsBlack()) return moves;

        for (Move m : moves) {
            if (m.getNewX() == col && m.getNewY() == targetRow) return moves;
        }

        int promotionRank = piece.getIsBlack() ? 0 : board.boardX - 1;
        ArrayList<Move> extra = new ArrayList<>();
        if (targetRow == promotionRank) {
            extra.add(new Promotion(piece, col, targetRow, board, PieceType.QUEEN));
            extra.add(new Promotion(piece, col, targetRow, board, PieceType.BISHOP));
            extra.add(new Promotion(piece, col, targetRow, board, PieceType.CASTLE));
            extra.add(new Promotion(piece, col, targetRow, board, PieceType.HORSE));
        } else {
            extra.add(new Move(piece, col, targetRow, board));
        }

        if (!ignoreCheck) {
            extra.removeIf(m -> board.checkEvaluator(m));
        }

        moves.addAll(extra);
        return moves;
    }
}
