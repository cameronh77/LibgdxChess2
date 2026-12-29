package io.github.chess_sequel.engine.pieces.factories.factions;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.classic.*;
import io.github.chess_sequel.engine.pieces.factories.PieceFactory;

public class ClassicFactory {

    public static void register() {
        PieceFactory.register("classic-pawn",   Pawn::new,   PieceType.PAWN,   Faction.CLASSIC);
        PieceFactory.register("classic-bishop",  Bishop::new, PieceType.BISHOP, Faction.CLASSIC);
        PieceFactory.register("classic-horse",   Horse::new,  PieceType.HORSE,  Faction.CLASSIC);
        PieceFactory.register("classic-queen",   Queen::new,  PieceType.QUEEN,  Faction.CLASSIC);
        PieceFactory.register("classic-castle",  Castle::new, PieceType.CASTLE, Faction.CLASSIC);
        PieceFactory.register("classic-king",    King::new,   PieceType.KING);
    }
}
