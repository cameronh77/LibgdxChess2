package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.auras.DocentAura;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.classic.Castle;

import java.util.ArrayList;

/**
 * Archives faction — castle slot.
 *
 * Moves like a rook. Also places a {@link DocentAura} on the board at match start that grants
 * all other friendly pieces Cross-Reference: the ability to teleport to any empty square that is
 * cardinally adjacent (N/S/E/W) to the Docent, regardless of what is in between.
 *
 * The aura follows the Docent automatically (reads Docent's current position each turn).
 */
public class Docent extends Castle {

    private DocentAura docentAura;

    public Docent(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "docent", ChessClass.STRATEGY);
    }

    @Override
    public String getDescription() {
        return "Moves like a rook. Grants Cross-Reference: friendly pieces may jump to any empty square cardinally adjacent to the Docent.";
    }

    @Override
    public ArrayList<Move> generateBaseMoves(Board board, Boolean ignoreCheck) {
        return super.generateBaseMoves(board, ignoreCheck);
    }

    @Override
    public void onStart(Board board) {
        super.onStart(board);
        docentAura = new DocentAura(this);
        board.addAura(docentAura);
    }

    @Override
    public void onCapture(io.github.chess_sequel.engine.pieces.Piece piece) {
        super.onCapture(piece);
        if (activeBoard != null && docentAura != null) {
            activeBoard.removeAura(docentAura);
        }
    }

    @Override
    public void undoOnCapture(io.github.chess_sequel.engine.pieces.Piece piece) {
        super.undoOnCapture(piece);
        if (activeBoard != null && docentAura != null) {
            activeBoard.addAura(docentAura);
        }
    }
}
