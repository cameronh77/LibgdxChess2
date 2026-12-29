package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * At the end of your turn, if only the king is alive on your side, summon one random
 * Castle, Horse, or Bishop on an empty back-row tile.
 */
public class BailOutPassive extends PassiveKingPower {

    private static final PieceType[] OPTIONS = {PieceType.CASTLE, PieceType.HORSE, PieceType.BISHOP};
    private static final Random RNG = new Random();

    public BailOutPassive(Piece king) {
        super(king, "Bail Out");
    }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean isCheck) {
        return moves;
    }

    @Override
    public String getIconPath() { return "kingPowers/bail-out.png"; }

    @Override
    public String getDescription() { return "At the end of your turn, if you have no other pieces, summon a random Castle, Horse, or Bishop."; }

    @Override
    public void onTurnEnd(Board board) {
        boolean isBlack = owner.isBlack();
        for (Piece p : board.getPieces()) {
            if (p.isBlack() == isBlack && p.getPieceType() != PieceType.KING) return;
        }

        List<int[]> spots = emptyBackRowTiles(board, isBlack);
        if (spots.isEmpty()) return;

        int[] spot = spots.get(0);
        PieceType type = OPTIONS[RNG.nextInt(OPTIONS.length)];
        Piece piece = PieceFactory.random(type, spot[0], spot[1], isBlack);
        if (piece == null) return;
        board.addToBoard(piece);
        piece.onStart(board);
    }

    private List<int[]> emptyBackRowTiles(Board board, boolean isBlack) {
        int backRow = isBlack ? board.boardY - 1 : 0;
        List<int[]> spots = new ArrayList<>();
        for (int c = 0; c < board.boardX; c++) {
            if (board.getTiles().get(c).get(backRow).getPiece() == null) spots.add(new int[]{c, backRow});
        }
        Collections.shuffle(spots, RNG);
        return spots;
    }
}
