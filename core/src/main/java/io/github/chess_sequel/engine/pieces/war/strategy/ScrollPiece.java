package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.location.board.MatchBoard;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.TurnCondition;
import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.Piece;

import java.util.ArrayList;

/**
 * Passive piece placed by {@link Scribe} and {@link ScrollPawn} on their departure square.
 * Cannot move. Belongs to the opposite team of its owner so that friendly pieces can land on it.
 * When a friendly piece captures it, that piece gets a free extra move.
 */
public class ScrollPiece extends Piece {

    private final Piece owner;
    private boolean wasTriggered = false;

    public ScrollPiece(Piece owner, int col, int row, Board board) {
        super(col, row, !owner.isBlack(), "scroll", ChessClass.STRATEGY);
        this.owner = owner;
        this.activeBoard = board;
    }

    @Override
    public String getFilePath() {
        return "pieces/strategy/" + (owner.isBlack() ? "black" : "white") + "-scroll-pawn.png";
    }

    @Override
    public ArrayList<Move> generateBaseMoves(Board board, Boolean ignoreCheck) {
        return new ArrayList<>();
    }

    @Override
    public void onCapture(Piece captor) {
        super.onCapture(captor);
        if (owner == null || captor.isBlack() != owner.isBlack()) return;
        if (activeBoard == null) return;

        wasTriggered = true;

        if (activeBoard instanceof MatchBoard) {
            ((MatchBoard) activeBoard).incrementScrollsCollected();
        }

        TurnCondition c = new TurnCondition(captor.isBlack());
        for (Piece p : new ArrayList<>(activeBoard.getPieces())) {
            if (p != captor && p.isBlack() == captor.isBlack()) {
                c = c.withActor(p);
            }
        }
        activeBoard.setTurnCondition(c);

        activeBoard.setWhiteToMove(!activeBoard.getWhiteToMove());
    }

    @Override
    public void undoOnCapture(Piece captor) {
        super.undoOnCapture(captor);
        if (!wasTriggered) return;
        wasTriggered = false;

        if (activeBoard instanceof MatchBoard) {
            ((MatchBoard) activeBoard).decrementScrollsCollected();
        }

        activeBoard.setWhiteToMove(!activeBoard.getWhiteToMove());
        // TurnCondition is restored by Move.undo() via previousCondition
    }
}
