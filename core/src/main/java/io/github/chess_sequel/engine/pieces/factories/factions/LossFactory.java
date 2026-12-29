package io.github.chess_sequel.engine.pieces.factories.factions;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;
import io.github.chess_sequel.engine.pieces.war.loss.*;

public class LossFactory {

    public static void register() {
        PieceFactory.register("loss-pawn",         LossPawn::new,        PieceType.PAWN,   Faction.LOSS);
        PieceFactory.register("loss-bishop",        LossBishop::new,      PieceType.BISHOP, Faction.LOSS);
        PieceFactory.register("horseless-headman",  HorselessHeadman::new, PieceType.HORSE,  Faction.LOSS);
        PieceFactory.register("loss-castle",        LossCastle::new,      PieceType.CASTLE, Faction.LOSS);
        PieceFactory.register("phylactery-queen",   PhylacteryQueen::new, PieceType.QUEEN,  Faction.LOSS);
        PieceFactory.register("loss-king",          LossKing::new,        PieceType.KING);
    }
}
