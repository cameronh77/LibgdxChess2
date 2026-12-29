package io.github.chess_sequel.engine.pieces.factories.factions;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.pieces.goblin.*;

public class GoblinFactory {

    public static void register() {
        PieceFactory.register("goblin-pawn",  Goblin::new,      PieceType.PAWN,   Faction.GOBLIN);
        PieceFactory.register("goblin-drill", GoblinDrill::new, PieceType.BISHOP, Faction.GOBLIN);
        PieceFactory.register("slime-steed",  SlimeSteed::new,  PieceType.HORSE,  Faction.GOBLIN);
        PieceFactory.register("goblin-queen", GoblinQueen::new, PieceType.QUEEN,  Faction.GOBLIN);
        PieceFactory.register("toll-gate",    TollGate::new,    PieceType.CASTLE, Faction.GOBLIN);
        PieceFactory.register("goblin-king",  GoblinKing::new,  PieceType.KING);
    }
}
