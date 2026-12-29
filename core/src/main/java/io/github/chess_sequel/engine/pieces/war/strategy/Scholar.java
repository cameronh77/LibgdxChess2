package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.location.board.AlterLayoutBoard;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.classic.Bishop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

/**
 * Archives faction — bishop slot.
 *
 * Moves like a bishop AND can also move exactly as the last piece that moved (friend or foe).
 * Uses a stack to track the last-moved piece via {@link #postMove}/{@link #undoPostMove}, which
 * fire for every piece after every move — so Scholar passively observes the whole game.
 *
 * Implementation note: to generate mimic moves, the reference piece is temporarily relocated
 * to Scholar's position, its base moves are generated, then everything is restored. All
 * generated destinations are converted to plain {@link Move}s with Scholar as the mover.
 */
public class Scholar extends Bishop {

    private final Deque<Piece> lastMovedStack = new ArrayDeque<>();

    public Scholar(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "scholar", ChessClass.STRATEGY);
    }

    @Override
    public String getDescription() {
        return "Moves like a bishop OR exactly like the last piece that moved (friend or foe).";
    }

    @Override
    public ArrayList<Move> generateBaseMoves(Board board, Boolean ignoreCheck) {
        if (board instanceof AlterLayoutBoard) return generateAlterLayoutMoves(board);

        // Collect all moves without internal check filter; filter once at the end
        ArrayList<Move> moves = new ArrayList<>(super.generateBaseMoves(board, true));
        moves.addAll(getMimicMoves(board));

        if (!ignoreCheck) {
            ArrayList<Move> safe = new ArrayList<>();
            for (Move m : moves) {
                if (!board.checkEvaluator(m)) safe.add(m);
            }
            return safe;
        }

        return moves;
    }

    private ArrayList<Move> getMimicMoves(Board board) {
        Piece mimic = lastMovedStack.isEmpty() ? null : lastMovedStack.peek();
        if (mimic == null || !board.getPieces().contains(mimic) || mimic == this) {
            return new ArrayList<>();
        }

        int savedCol = mimic.getCol();
        int savedRow = mimic.getRow();
        boolean savedBlack = mimic.isBlack();

        // Temporarily place mimic at Scholar's position
        board.getTiles().get(savedCol).get(savedRow).setPiece(null);
        board.getTiles().get(col).get(row).setPiece(mimic);
        mimic.setCol(col);
        mimic.setRow(row);
        mimic.setIsBlack(isBlack);

        ArrayList<Move> raw = mimic.generateBaseMoves(board, true);

        // Restore
        board.getTiles().get(col).get(row).setPiece(this);
        board.getTiles().get(savedCol).get(savedRow).setPiece(mimic);
        mimic.setCol(savedCol);
        mimic.setRow(savedRow);
        mimic.setIsBlack(savedBlack);

        // Convert to Scholar as moving piece, deduplicating against existing bishop moves
        ArrayList<Move> result = new ArrayList<>();
        for (Move m : raw) {
            result.add(new Move(this, m.getNewX(), m.getNewY(), board));
        }
        return result;
    }

    @Override
    public void postMove(Move move, Board board) {
        if (move.getMovingPiece() == this) return;
        lastMovedStack.push(move.getMovingPiece());
    }

    @Override
    public void undoPostMove(Move move, Board board) {
        if (move.getMovingPiece() == this) return;
        if (!lastMovedStack.isEmpty()) lastMovedStack.pop();
    }
}
