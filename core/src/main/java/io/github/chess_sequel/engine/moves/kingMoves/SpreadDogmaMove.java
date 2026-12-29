package io.github.chess_sequel.engine.moves.kingMoves;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;
import io.github.chess_sequel.engine.powers.pieceAltering.ContagiousStuck;

/**
 * Applies ContagiousStuck to a targeted enemy piece. The player clicks the enemy's tile
 * to select the target. The presence of ContagiousStuck also serves as the permanent
 * "dogma'd" flag preventing re-infection.
 */
public class SpreadDogmaMove extends KingMove {

    private static final int DOGMA_DURATION = 4;

    private final Piece target;
    private ContagiousStuck dogma;

    public SpreadDogmaMove(Piece king, Piece target, Board board, ActiveKingPower power) {
        super(king, target.getCol(), target.getRow(), board, power);
        this.target = target;
    }

    @Override
    protected void applyEffect() {
        dogma = new ContagiousStuck(DOGMA_DURATION);
        target.getAlterMovePowers().add(dogma);
    }

    @Override
    protected void revertEffect() {
        target.getAlterMovePowers().remove(dogma);
        dogma = null;
    }

    @Override
    public boolean requiresSelection() { return true; }
}
