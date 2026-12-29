package io.github.chess_sequel.engine.moves;

import io.github.chess_sequel.engine.auras.Aura;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;

import java.util.ArrayList;

/**
 * Move for the "Never Ending Journey" passive. The pawn passes through the promotion
 * square (potentially capturing a piece there), then teleports to an empty tile on its
 * own back row instead of promoting. As payment for cycling, the lowest-value enemy
 * piece (excluding the king) is also removed from the board.
 */
public class JourneyMove extends Move {

    private final int promotionCol;
    private final int promotionRow;
    private final int landCol;
    private final int landRow;
    private final Piece promotionCapture;
    private Piece capturedEnemy;

    public JourneyMove(Piece pawn, int promotionCol, int promotionRow,
                       int landCol, int landRow, Board board) {
        super(pawn, landCol, landRow, board);
        this.capturedPiece = null; // landing tile is empty; base constructor would wrongly grab it
        this.promotionCol = promotionCol;
        this.promotionRow = promotionRow;
        this.landCol = landCol;
        this.landRow = landRow;
        this.promotionCapture = board.getTiles().get(promotionCol).get(promotionRow).getPiece();
    }

    @Override
    public void execute() {
        previousCondition = board.getTurnCondition();

        board.getTiles().get(oldX).get(oldY).setPiece(null);

        if (promotionCapture != null) {
            board.getPieces().remove(promotionCapture);
            promotionCapture.onCapture(movingPiece);
        }

        board.getTiles().get(landCol).get(landRow).setPiece(movingPiece);
        movingPiece.setCol(landCol);
        movingPiece.setRow(landRow);
        movingPiece.setIsFirstMove(false);

        for (Aura aura : new ArrayList<>(board.getBoardAuras())) {
            aura.onLand(movingPiece, landCol, landRow, board);
        }

        capturedEnemy = findWeakestEnemy(board);
        if (capturedEnemy != null) {
            board.getTiles().get(capturedEnemy.getCol()).get(capturedEnemy.getRow()).setPiece(null);
            board.getPieces().remove(capturedEnemy);
            capturedEnemy.onCapture(movingPiece);
        }

        board.setEnPassantTile(null);

        if (endsTurn()) board.setWhiteToMove(!board.getWhiteToMove());
        board.tick();
        for (Piece p : new ArrayList<>(board.getPieces())) p.postMove(this, board);
    }

    @Override
    public void undo() {
        for (Aura aura : new ArrayList<>(board.getBoardAuras())) {
            aura.onUndoLand(movingPiece, landCol, landRow, board);
        }

        if (capturedEnemy != null) {
            board.getPieces().add(capturedEnemy);
            board.getTiles().get(capturedEnemy.getCol()).get(capturedEnemy.getRow()).setPiece(capturedEnemy);
            capturedEnemy.undoOnCapture(movingPiece);
        }

        board.getTiles().get(landCol).get(landRow).setPiece(null);
        board.getTiles().get(oldX).get(oldY).setPiece(movingPiece);
        movingPiece.setCol(oldX);
        movingPiece.setRow(oldY);
        movingPiece.setIsFirstMove(isFirstMove);

        if (promotionCapture != null) {
            board.getPieces().add(promotionCapture);
            board.getTiles().get(promotionCol).get(promotionRow).setPiece(promotionCapture);
            promotionCapture.undoOnCapture(movingPiece);
        }

        board.setEnPassantTile(enPassantTile);
        board.setTurnCondition(previousCondition);

        if (endsTurn()) board.setWhiteToMove(!board.getWhiteToMove());
        for (Piece p : new ArrayList<>(board.getPieces())) p.undoPostMove(this, board);
        board.untick();
    }

    private Piece findWeakestEnemy(Board board) {
        Piece weakest = null;
        int lowestValue = Integer.MAX_VALUE;
        for (Piece p : board.getPieces()) {
            if (p.isBlack() == movingPiece.isBlack()) continue;
            if (p.getPieceType() == PieceType.KING) continue;
            int value = pieceValue(p.getPieceType());
            if (value < lowestValue) {
                lowestValue = value;
                weakest = p;
            }
        }
        return weakest;
    }

    private static int pieceValue(PieceType type) {
        switch (type) {
            case PAWN:   return 1;
            case HORSE:
            case BISHOP: return 3;
            case CASTLE: return 5;
            case QUEEN:  return 9;
            default:     return Integer.MAX_VALUE;
        }
    }
}
