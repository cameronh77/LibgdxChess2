package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.EnPassant;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.Promotion;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.classic.Pawn;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Passive lower-class king power: "The 99%".
 * Each friendly pawn can reach any square that any other friendly pawn could currently
 * move to from that pawn's actual position. The whole swarm shares one collective
 * move pool — if one pawn can capture something, all of them can reach that square.
 */
public class The99Passive extends PassiveKingPower {

    public The99Passive(Piece king) {
        super(king, "The 99%");
    }

    @Override
    public String getIconPath() { return "kingPowers/the-99.png"; }

    @Override
    public String getDescription() { return "Each pawn can move to any square that any other friendly pawn could currently reach."; }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean ignoreCheck) {
        if (!(piece instanceof Pawn)) return moves;
        if (piece.getIsBlack() != owner.getIsBlack()) return moves;
        if (piece.getIsBlack() != board.getWhiteToMove()) return moves;

        Set<Long> existing = new HashSet<>();
        for (Move m : moves) existing.add(encodePos(m.getNewX(), m.getNewY()));

        int promotionRank = piece.getIsBlack() ? 0 : board.boardX - 1;
        ArrayList<Move> extra = new ArrayList<>();

        for (Piece other : new ArrayList<>(board.getPieces())) {
            if (other == piece) continue;
            if (other.isBlack() != piece.isBlack()) continue;
            if (other.getPieceType() != PieceType.PAWN) continue;

            for (Move m : other.generateBaseMoves(board, true)) {
                long key = encodePos(m.getNewX(), m.getNewY());
                if (existing.contains(key)) continue;
                existing.add(key);

                int destX = m.getNewX(), destY = m.getNewY();
                if (destY == promotionRank) {
                    extra.add(new Promotion(piece, destX, destY, board, PieceType.QUEEN));
                    extra.add(new Promotion(piece, destX, destY, board, PieceType.BISHOP));
                    extra.add(new Promotion(piece, destX, destY, board, PieceType.CASTLE));
                    extra.add(new Promotion(piece, destX, destY, board, PieceType.HORSE));
                } else if (m instanceof EnPassant) {
                    extra.add(new EnPassant(piece, destX, destY, board));
                } else {
                    extra.add(new Move(piece, destX, destY, board));
                }
            }
        }

        if (!ignoreCheck) {
            extra.removeIf(m -> board.checkEvaluator(m));
        }

        moves.addAll(extra);
        return moves;
    }

    private static long encodePos(int col, int row) {
        return (long) col * 100 + row;
    }
}
