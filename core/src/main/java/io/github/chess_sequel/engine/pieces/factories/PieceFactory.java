package io.github.chess_sequel.engine.pieces.factories;

import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.PieceType;
import io.github.chess_sequel.engine.pieces.factories.factions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central factory that maps string identifiers (from JSON) to concrete piece instances.
 * Each faction registers its pieces via a static {@code register()} call in the static block.
 * New factions add one line here; new pieces add one line in their faction factory.
 */
public class PieceFactory {

    @FunctionalInterface
    public interface PieceSupplier {
        Piece create(int col, int row, boolean isBlack);
    }

    private static final Map<String, PieceSupplier> REGISTRY = new HashMap<>();
    private static final Map<PieceType, List<PieceSupplier>> POOLS = new HashMap<>();
    private static final Map<Faction, List<PieceSupplier>> FACTION_POOLS = new HashMap<>();

    static {
        ClassicFactory.register();
        GoblinFactory.register();
        StrategyFactory.register();
        ConflictFactory.register();
        LossFactory.register();
    }

    public static void register(String id, PieceSupplier fn) {
        REGISTRY.put(id, fn);
    }

    public static void register(String id, PieceSupplier fn, PieceType poolType) {
        REGISTRY.put(id, fn);
        POOLS.computeIfAbsent(poolType, k -> new ArrayList<>()).add(fn);
    }

    public static void register(String id, PieceSupplier fn, Faction faction) {
        REGISTRY.put(id, fn);
        FACTION_POOLS.computeIfAbsent(faction, k -> new ArrayList<>()).add(fn);
    }

    public static void register(String id, PieceSupplier fn, PieceType poolType, Faction faction) {
        REGISTRY.put(id, fn);
        POOLS.computeIfAbsent(poolType, k -> new ArrayList<>()).add(fn);
        FACTION_POOLS.computeIfAbsent(faction, k -> new ArrayList<>()).add(fn);
    }

    /** Creates a piece by string ID. {@code isShop=true} produces a white piece for shop display. */
    public static Piece generatePiece(String name, int x, int y, boolean isShop) {
        PieceSupplier supplier = REGISTRY.get(name);
        return supplier != null ? supplier.create(x, y, !isShop) : null;
    }

    /** Returns a random piece from the registered pool for the given type. */
    public static Piece random(PieceType type, int col, int row, boolean isBlack) {
        List<PieceSupplier> pool = POOLS.get(type);
        if (pool == null || pool.isEmpty()) return null;
        return pool.get((int)(Math.random() * pool.size())).create(col, row, isBlack);
    }

    /** Returns a random non-king piece from the given faction's shop pool. */
    public static Piece randomFromFaction(Faction faction, int col, int row, boolean isBlack) {
        List<PieceSupplier> pool = FACTION_POOLS.get(faction);
        if (pool == null || pool.isEmpty()) return null;
        return pool.get((int)(Math.random() * pool.size())).create(col, row, isBlack);
    }

    /**
     * Returns a faction-weighted random shop piece. Classic kings draw 80% from the current
     * section's faction; all others draw 80% from their own faction, 20% classic.
     */
    public static Piece randomFactionPiece(Faction playerFaction, String sectionId, int col, int row) {
        Faction primaryFaction = playerFaction == Faction.CLASSIC
            ? (sectionId != null ? Faction.fromString(sectionId) : Faction.CLASSIC)
            : playerFaction;
        Faction faction = Math.random() < 0.8 ? primaryFaction : Faction.CLASSIC;
        return randomFromFaction(faction, col, row, false);
    }
}
