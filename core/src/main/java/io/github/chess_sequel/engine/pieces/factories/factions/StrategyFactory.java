package io.github.chess_sequel.engine.pieces.factories.factions;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.pieces.war.strategy.*;
import io.github.chess_sequel.engine.pieces.war.strategy.oldstrategy.*;

public class StrategyFactory {

    public static void register() {
        // Legacy strategy pieces (preserved)
        PieceFactory.register("trap-pawn",      TrapPawn::new,      PieceType.PAWN,   Faction.STRATEGY);
        PieceFactory.register("prophet-bishop",  ProphetBishop::new, PieceType.BISHOP, Faction.STRATEGY);
        PieceFactory.register("commander",       Commander::new,     PieceType.HORSE,  Faction.STRATEGY);
        PieceFactory.register("rampart",         Rampart::new,       PieceType.CASTLE, Faction.STRATEGY);
        PieceFactory.register("strategy-queen",  StrategyQueen::new, PieceType.QUEEN,  Faction.STRATEGY);
        PieceFactory.register("strategy-king",   StrategyKing::new,  PieceType.KING);

        // Archives faction (new strategy pieces)
        PieceFactory.register("scroll-pawn",    ScrollPawn::new,    PieceType.PAWN,   Faction.STRATEGY);
        PieceFactory.register("scribe",         Scribe::new,        PieceType.HORSE,  Faction.STRATEGY);
        PieceFactory.register("scholar",        Scholar::new,       PieceType.BISHOP, Faction.STRATEGY);
        PieceFactory.register("docent",         Docent::new,        PieceType.CASTLE, Faction.STRATEGY);
        PieceFactory.register("atlas",          Atlas::new,         PieceType.QUEEN,  Faction.STRATEGY);
        PieceFactory.register("archivist",      Archivist::new,     PieceType.KING);
    }
}
