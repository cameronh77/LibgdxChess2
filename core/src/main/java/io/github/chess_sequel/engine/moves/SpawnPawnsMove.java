package io.github.chess_sequel.engine.moves;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.pieces.PieceType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Spawns a fixed number of random pawns on empty tiles in the first two rows of the board.
 * Used by Levy. Does not end the turn and is fully undoable — spawned pieces are tracked
 * and removed on undo.
 */
public class SpawnPawnsMove extends Move {

    private final int count;
    private final ArrayList<Piece> spawned = new ArrayList<>();

    public SpawnPawnsMove(Piece king, Board board, int count) {
        super(king, king.getCol(), king.getRow(), board);
        this.count = count;
    }

    @Override
    public void execute() {
        spawned.clear();
        if (count <= 0) return;

        List<int[]> spots = emptySpawnTiles();
        for (int i = 0; i < Math.min(count, spots.size()); i++) {
            int[] spot = spots.get(i);
            Piece pawn = PieceFactory.random(PieceType.PAWN, spot[0], spot[1], movingPiece.isBlack());
            if (pawn == null) continue;
            board.addToBoard(pawn);
            pawn.onStart(board);
            spawned.add(pawn);
        }
    }

    @Override
    public void undo() {
        for (Piece p : spawned) {
            board.getTiles().get(p.getCol()).get(p.getRow()).setPiece(null);
            board.getPieces().remove(p);
            p.onCapture(null);
        }
        spawned.clear();
    }

    @Override
    public boolean endsTurn() { return false; }

    @Override
    public boolean requiresSelection() { return false; }

    private List<int[]> emptySpawnTiles() {
        boolean isBlack = movingPiece.isBlack();
        int backRow = isBlack ? board.boardY - 1 : 0;

        List<int[]> spots = new ArrayList<>();
        for (int c = 0; c < board.boardX; c++) {
            if (board.getTiles().get(c).get(backRow).getPiece() == null) spots.add(new int[]{c, backRow});
        }
        Collections.shuffle(spots);
        return spots;
    }
}
