package io.github.chess_sequel.engine.pieces.factories.factions;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.pieces.war.conflict.*;

public class ConflictFactory {

    public static void register() {
        PieceFactory.register("barbarian",       Barbarian::new,      PieceType.PAWN,   Faction.CONFLICT);
        PieceFactory.register("conflict-bishop",  ConflictBishop::new, PieceType.BISHOP, Faction.CONFLICT);
        PieceFactory.register("cavalry",          Cavalry::new,        PieceType.HORSE,  Faction.CONFLICT);
        PieceFactory.register("berserker",        Berserker::new,      PieceType.QUEEN,  Faction.CONFLICT);
        PieceFactory.register("trebuchet",        Trebuchet::new,      PieceType.CASTLE, Faction.CONFLICT);
        PieceFactory.register("conflict-king",    ConflictKing::new,   PieceType.KING);
    }
}
