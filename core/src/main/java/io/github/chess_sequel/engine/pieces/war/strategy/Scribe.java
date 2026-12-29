package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.classic.Horse;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

/**
 * Archives faction — knight slot.
 *
 * Moves like a knight. Each time it moves it leaves a {@link ScrollPiece} on the square
 * it just vacated. The first friendly piece that steps onto the scroll gets a free extra move.
 */
public class Scribe extends Horse {

    private final Deque<ScrollPiece> placedScrolls = new ArrayDeque<>();

    public Scribe(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "scribe", ChessClass.STRATEGY);
    }

    @Override
    public String getDescription() {
        return "Moves like a knight. Leaves a scroll on every square it departs — the first friendly that steps on it moves again for free.";
    }

    @Override
    public ArrayList<Move> generateBaseMoves(Board board, Boolean ignoreCheck) {
        return super.generateBaseMoves(board, ignoreCheck);
    }

    @Override
    public void postMove(Move move, Board board) {
        if (move.getMovingPiece() != this) return;
        ScrollPiece scroll = new ScrollPiece(this, move.getOldX(), move.getOldY(), board);
        placedScrolls.push(scroll);
        board.addToBoard(scroll);
    }

    @Override
    public void undoPostMove(Move move, Board board) {
        if (move.getMovingPiece() != this) return;
        if (placedScrolls.isEmpty()) return;
        ScrollPiece scroll = placedScrolls.pop();
        board.getPieces().remove(scroll);
        // Only clear the tile if it still holds the scroll — undo() restores the moving
        // piece to this tile before undoPostMove runs, so we must not clobber it.
        if (board.getTiles().get(scroll.getCol()).get(scroll.getRow()).getPiece() == scroll) {
            board.getTiles().get(scroll.getCol()).get(scroll.getRow()).setPiece(null);
        }
    }
}
