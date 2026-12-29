package io.github.chess_sequel.engine.roster;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.Piece;

import java.util.function.Supplier;

/** Defines a playable king archetype: display name, icon, faction, flavour description, and king piece factory. */
public class KingDef {

    public final String displayName;
    public final String iconPath;
    public final Faction faction;
    public final String description;
    private final Supplier<Piece> kingFactory;

    public KingDef(String displayName, String iconPath, Faction faction, String description, Supplier<Piece> kingFactory) {
        this.displayName = displayName;
        this.iconPath = iconPath;
        this.faction = faction;
        this.description = description;
        this.kingFactory = kingFactory;
    }

    public Piece buildKing() {
        return kingFactory.get();
    }
}
