package io.github.chess_sequel.engine.roster;

import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.classic.*;
import io.github.chess_sequel.engine.pieces.goblin.*;
import io.github.chess_sequel.engine.pieces.war.conflict.*;
import io.github.chess_sequel.engine.pieces.war.loss.*;
import io.github.chess_sequel.engine.pieces.war.strategy.*;
import io.github.chess_sequel.engine.pieces.war.strategy.oldstrategy.*;

import java.util.*;
import java.util.function.BiFunction;

/**
 * Registry of every recruitable piece type. Each entry maps an ID to a display name,
 * faction, icon path, and piece factory. The assembly screen reads this to build
 * the roster UI from {@link io.github.chess_sequel.engine.save.PersistentData#recruitedPieceIds}.
 */
public class PieceRegistry {

    public static class Entry {
        public final String id;
        public final String displayName;
        public final String faction;
        public final String iconPath;
        private final BiFunction<Integer, Integer, Piece> factory;

        Entry(String id, String displayName, String faction, BiFunction<Integer, Integer, Piece> factory) {
            this.id = id;
            this.displayName = displayName;
            this.faction = faction;
            this.factory = factory;
            this.iconPath = factory.apply(0, 0).getFilePath();
        }

        public Piece build(int col, int row) { return factory.apply(col, row); }
    }

    private static final Map<String, Entry> BY_ID = new LinkedHashMap<>();

    static {
        register("classic-pawn",    "Pawn",           "classic",  (c, r) -> new Pawn(c, r, false));
        register("classic-bishop",  "Bishop",         "classic",  (c, r) -> new Bishop(c, r, false));
        register("classic-horse",   "Horse",          "classic",  (c, r) -> new Horse(c, r, false));
        register("classic-castle",  "Castle",         "classic",  (c, r) -> new Castle(c, r, false));
        register("classic-queen",   "Queen",          "classic",  (c, r) -> new Queen(c, r, false));

        register("goblin-pawn",     "Goblin",         "goblin",   (c, r) -> new Goblin(c, r, false));
        register("goblin-queen",    "Broodmother",    "goblin",   (c, r) -> new GoblinQueen(c, r, false));
        register("goblin-castle",   "Toll Gate",      "goblin",   (c, r) -> new TollGate(c, r, false));
        register("goblin-horse",    "Slime Steed",    "goblin",   (c, r) -> new SlimeSteed(c, r, false));
        register("goblin-drill",    "Drill",          "goblin",   (c, r) -> new GoblinDrill(c, r, false));

        register("strategy-pawn",   "Trap Pawn",      "strategy", (c, r) -> new TrapPawn(c, r, false));
        register("strategy-horse",  "Commander",      "strategy", (c, r) -> new Commander(c, r, false));
        register("strategy-queen",  "Strategy Queen", "strategy", (c, r) -> new StrategyQueen(c, r, false));
        register("strategy-bishop", "Prophet Bishop", "strategy", (c, r) -> new ProphetBishop(c, r, false));

        register("scroll-pawn",     "Scroll",         "strategy", (c, r) -> new ScrollPawn(c, r, false));
        register("scribe",          "Scribe",         "strategy", (c, r) -> new Scribe(c, r, false));
        register("scholar",         "Scholar",        "strategy", (c, r) -> new Scholar(c, r, false));
        register("docent",          "Docent",         "strategy", (c, r) -> new Docent(c, r, false));
        register("atlas",           "Atlas",          "strategy", (c, r) -> new Atlas(c, r, false));

        register("conflict-pawn",   "Barbarian",      "conflict", (c, r) -> new Barbarian(c, r, false));
        register("conflict-horse",  "Cavalry",        "conflict", (c, r) -> new Cavalry(c, r, false));
        register("conflict-castle", "Trebuchet",      "conflict", (c, r) -> new Trebuchet(c, r, false));
        register("conflict-bishop", "Conflict Bishop","conflict", (c, r) -> new ConflictBishop(c, r, false));
        register("conflict-queen",  "Berserker",      "conflict", (c, r) -> new Berserker(c, r, false));

        register("loss-pawn",       "Loss Pawn",      "loss",     (c, r) -> new LossPawn(c, r, false));
        register("loss-bishop",     "Loss Bishop",    "loss",     (c, r) -> new LossBishop(c, r, false));
        register("loss-castle",     "Loss Castle",    "loss",     (c, r) -> new LossCastle(c, r, false));
        register("loss-queen",      "Phylactery",     "loss",     (c, r) -> new PhylacteryQueen(c, r, false));
        register("loss-horse",      "Headman",        "loss",     (c, r) -> new HorselessHeadman(c, r, false));
    }

    private static void register(String id, String name, String faction,
                                 BiFunction<Integer, Integer, Piece> factory) {
        BY_ID.put(id, new Entry(id, name, faction, factory));
    }

    public static Entry get(String id) { return BY_ID.get(id); }

    public static Collection<Entry> all() { return BY_ID.values(); }

    public static List<Entry> forFaction(String faction) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : BY_ID.values()) {
            if (faction.equals(e.faction)) result.add(e);
        }
        return result;
    }
}
