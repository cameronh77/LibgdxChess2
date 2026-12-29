package io.github.chess_sequel.engine.powers.pieceAltering;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;

import java.util.ArrayList;

/**
 * Stuck debuff that spreads to adjacent enemies each turn (handled by DogmaSpreadPassive).
 * The presence of this power on a piece serves as a permanent "dogma'd" flag — it prevents
 * re-application even after the duration expires, so each piece can only be infected once.
 */
public class ContagiousStuck extends AlterMovePower {

    public ContagiousStuck(int duration) {
        super(null, duration);
    }

    @Override
    public ArrayList<Move> alterMoves(ArrayList<Move> moves, Board board, Boolean isCheck) {
        if (duration > 0) moves.clear();
        return moves;
    }
}
