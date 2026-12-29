package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;
import io.github.chess_sequel.engine.powers.pieceAltering.AlterMovePower;
import io.github.chess_sequel.engine.powers.pieceAltering.ContagiousStuck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * At the end of each turn, spreads Dogma from infected enemy pieces to one random
 * adjacent non-infected enemy. Only spreads when the source piece's ContagiousStuck
 * duration is greater than 1 (prevents spread on the last tick).
 */
public class DogmaSpreadPassive extends PassiveKingPower {

    private static final int SPREAD_DURATION = 4;
    private static final Random RNG = new Random();

    public DogmaSpreadPassive(Piece king) {
        super(king, "Dogma Spread");
    }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean isCheck) {
        return moves;
    }

    @Override
    public String getIconPath() { return "kingPowers/spread-dogma.png"; }

    @Override
    public String getDescription() { return "Dogma spreads from infected enemies to adjacent ones each turn."; }

    @Override
    public void onTurnEnd(Board board) {
        for (Piece infected : new ArrayList<>(board.getPieces())) {
            if (infected.isBlack() == owner.isBlack()) continue;

            ContagiousStuck dogma = getDogma(infected);
            if (dogma == null || dogma.getDuration() <= 1) continue;

            List<Piece> candidates = new ArrayList<>();
            for (Piece enemy : board.getPieces()) {
                if (enemy.isBlack() == owner.isBlack()) continue;
                if (enemy.getPieceType() == PieceType.KING) continue;
                if (getDogma(enemy) != null) continue;
                int dc = Math.abs(enemy.getCol() - infected.getCol());
                int dr = Math.abs(enemy.getRow() - infected.getRow());
                if (dc <= 1 && dr <= 1 && dc + dr > 0) candidates.add(enemy);
            }

            if (candidates.isEmpty()) continue;

            Collections.shuffle(candidates, RNG);
            candidates.get(0).getAlterMovePowers().add(new ContagiousStuck(SPREAD_DURATION));
        }
    }

    private ContagiousStuck getDogma(Piece p) {
        for (AlterMovePower amp : p.getAlterMovePowers()) {
            if (amp instanceof ContagiousStuck) return (ContagiousStuck) amp;
        }
        return null;
    }
}
