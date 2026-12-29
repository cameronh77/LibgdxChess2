package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MaintainThreePassive extends PassiveKingPower {

    public MaintainThreePassive(Piece king) {
        super(king, "Maintain 3");
    }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean isCheck) {
        return moves;
    }

    @Override
    public String getIconPath() { return "kingPowers/maintain-three.png"; }

    @Override
    public String getDescription() { return "At the end of your turn, spawn random pawns until you have at least 3 pieces."; }

    @Override
    public void onTurnEnd(Board board) {
        boolean isBlack = owner.isBlack();
        int existing = 0;
        for (Piece p : board.getPieces()) {
            if (p.isBlack() == isBlack && p.getPieceType() != PieceType.KING) existing++;
        }
        int toSpawn = Math.max(0, 3 - existing);
        if (toSpawn == 0) return;

        List<int[]> spots = emptyBackRowTiles(board, isBlack);
        for (int i = 0; i < Math.min(toSpawn, spots.size()); i++) {
            int[] spot = spots.get(i);
            Piece pawn = PieceFactory.random(PieceType.PAWN, spot[0], spot[1], isBlack);
            if (pawn == null) continue;
            board.addToBoard(pawn);
            pawn.onStart(board);
        }
    }

    private List<int[]> emptyBackRowTiles(Board board, boolean isBlack) {
        int backRow = isBlack ? board.boardY - 1 : 0;
        List<int[]> spots = new ArrayList<>();
        for (int c = 0; c < board.boardX; c++) {
            if (board.getTiles().get(c).get(backRow).getPiece() == null) spots.add(new int[]{c, backRow});
        }
        Collections.shuffle(spots);
        return spots;
    }
}
