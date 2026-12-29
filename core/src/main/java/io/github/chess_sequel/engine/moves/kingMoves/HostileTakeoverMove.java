package io.github.chess_sequel.engine.moves.kingMoves;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;

/**
 * Switches the team of a target enemy piece, adding it to the moving player's side.
 * Auto-executes (no board click needed) — the target is chosen randomly in the generating active.
 */
public class HostileTakeoverMove extends KingMove {

    private final Piece target;

    public HostileTakeoverMove(Piece king, Piece target, Board board, ActiveKingPower power) {
        super(king, king.getCol(), king.getRow(), board, power);
        this.target = target;
    }

    @Override
    protected void applyEffect() {
        target.switchTeam();
    }

    @Override
    protected void revertEffect() {
        target.switchTeam();
    }

    @Override
    public boolean requiresSelection() { return false; }
}
