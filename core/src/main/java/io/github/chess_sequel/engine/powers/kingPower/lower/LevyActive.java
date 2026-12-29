package io.github.chess_sequel.engine.powers.kingPower.lower;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.SpawnPawnsMove;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;

import java.util.ArrayList;

public class LevyActive extends ActiveKingPower {

    private final Piece king;

    public LevyActive(Piece king) {
        this.king = king;
        this.charges = -1;
    }

    @Override
    public String getName() { return "Levy"; }

    @Override
    public String getIconPath() { return "kingPowers/levy.png"; }

    @Override
    public String getDescription() { return "Summon 2 random pawns on your back rows."; }

    @Override
    public ArrayList<Move> generateMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();
        moves.add(new SpawnPawnsMove(king, board, 2));
        return moves;
    }
}
