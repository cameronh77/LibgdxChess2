package io.github.chess_sequel.engine.pieces;

public enum Faction {
    CLASSIC("classic"),
    GOBLIN("goblin"),
    STRATEGY("strategy"),
    CONFLICT("conflict"),
    LOSS("loss"),
    PAWN("pawn"),
    UPPER("upper");

    private final String id;

    Faction(String id) { this.id = id; }

    public String getId() { return id; }

    public static Faction fromString(String s) {
        for (Faction f : values()) {
            if (f.id.equalsIgnoreCase(s)) return f;
        }
        return CLASSIC;
    }
}
