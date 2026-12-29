package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * At the end of each turn, returns the previously stolen active power to the opponent,
 * then steals a new random opponent active and adds it to the owner's active slots.
 * The stolen power replaces Tariffs in the active list for one turn.
 */
public class TariffsPassive extends PassiveKingPower {

    private static final Random RNG = new Random();
    private ActiveKingPower stolenPower;

    public TariffsPassive(Piece king) {
        super(king, "Tariffs");
    }

    @Override
    public ArrayList<Move> alterMoves(Piece piece, ArrayList<Move> moves, Board board, Boolean isCheck) {
        return moves;
    }

    @Override
    public String getIconPath() { return "kingPowers/tariffs.png"; }

    @Override
    public String getDescription() { return "Each turn, steal a random opponent active power. It replaces itself with the stolen power for that turn."; }

    @Override
    public void onTurnEnd(Board board) {
        Piece opponentKing = findOpponentKing(board);

        if (stolenPower != null) {
            owner.removeActivePower(stolenPower);
            if (opponentKing != null) opponentKing.addActivePower(stolenPower);
            stolenPower = null;
        }

        if (opponentKing == null || opponentKing.getActivePowers().isEmpty()) return;

        List<ActiveKingPower> actives = new ArrayList<>(opponentKing.getActivePowers());
        Collections.shuffle(actives, RNG);
        stolenPower = actives.get(0);
        opponentKing.removeActivePower(stolenPower);
        owner.addActivePower(stolenPower);
    }

    private Piece findOpponentKing(Board board) {
        for (Piece p : board.getPieces()) {
            if (p.isBlack() != owner.isBlack() && p.getPieceType() == PieceType.KING) return p;
        }
        return null;
    }
}
