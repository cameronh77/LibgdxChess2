package io.github.chess_sequel.engine.pieces.factories;

import io.github.chess_sequel.engine.interactables.ShopEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.pieces.classic.King;
import io.github.chess_sequel.engine.pieces.factories.powers.ClassicPowerFactory;
import io.github.chess_sequel.engine.pieces.factories.powers.GoblinPowerFactory;
import io.github.chess_sequel.engine.pieces.factories.powers.LowerPowerFactory;
import io.github.chess_sequel.engine.pieces.factories.powers.StrategyPowerFactory;
import io.github.chess_sequel.engine.pieces.factories.powers.UpperPowerFactory;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;
import io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower;
import io.github.chess_sequel.engine.powers.kingPower.PreKingPower;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Registry that maps {@code "power-*"} string identifiers to power definitions.
 * Each definition bundles the faction, prerequisites, shop effect, and piece applier in one place.
 *
 * Powers are registered by faction-specific factory classes (ClassicPowerFactory, etc.) called
 * from the static block — the same pattern used by PieceFactory.
 * Adding a new power = one {@link #register} call in the appropriate faction factory.
 */
public class KingPowerFactory {

    /** MIXED/RANDOM = class orb (draws from the player's class pool). MAP = zone-specific orb. */
    public enum OrbType { ACTIVE, PASSIVE, MIXED, RANDOM, MAP }

    private static final Random RNG = new Random();

    static class PowerDef {
        final String id;
        final Faction faction;
        final List<String> prerequisites;
        final ShopEffect effect;
        final Consumer<Piece> applier;

        PowerDef(String id, Faction faction, List<String> prerequisites,
                 ShopEffect effect, Consumer<Piece> applier) {
            this.id = id;
            this.faction = faction;
            this.prerequisites = prerequisites != null ? prerequisites : Collections.emptyList();
            this.effect = effect;
            this.applier = applier;
        }
    }

    // LinkedHashMap preserves insertion order, which determines orb draw ordering.
    private static final LinkedHashMap<String, PowerDef> REGISTRY = new LinkedHashMap<>();
    // Maps each power class to its string ID for the reverse lookup in getOwnedIds().
    private static final Map<Class<?>, String> CLASS_TO_ID = new HashMap<>();
    private static final Map<String, List<String>> ZONE_POOLS = new HashMap<>();

    static {
        ClassicPowerFactory.register();
        GoblinPowerFactory.register();
        StrategyPowerFactory.register();
        LowerPowerFactory.register();
        UpperPowerFactory.register();
    }

    /** Registers a power with no prerequisites. {@code classes} are the power class(es) that map back to this ID. */
    public static void register(String id, Faction faction,
                                ShopEffect effect, Consumer<Piece> applier,
                                Class<?>... classes) {
        register(id, faction, null, effect, applier, classes);
    }

    /** Registers a power with prerequisites. */
    public static void register(String id, Faction faction, List<String> prerequisites,
                                ShopEffect effect, Consumer<Piece> applier,
                                Class<?>... classes) {
        REGISTRY.put(id, new PowerDef(id, faction, prerequisites, effect, applier));
        for (Class<?> cls : classes) CLASS_TO_ID.put(cls, id);
    }

    /** Registers a power as available in a specific zone's map orb pool. */
    public static void registerZonePower(String zoneId, String powerId) {
        ZONE_POOLS.computeIfAbsent(zoneId, k -> new ArrayList<>()).add(powerId);
    }

    /** Returns the {@link ShopEffect} for the given power ID, or {@code null} if unrecognised. */
    public static ShopEffect createEffect(String id) {
        PowerDef def = REGISTRY.get(id);
        return def != null ? def.effect : null;
    }

    /** Directly attaches a named power to any piece — used when assigning powers to bot lead pieces. */
    public static void applyPowerToPiece(String id, Piece piece) {
        PowerDef def = REGISTRY.get(id);
        if (def != null) def.applier.accept(piece);
    }

    /**
     * Generates 2 power offers for an orb purchase.
     *
     * For MIXED/RANDOM/ACTIVE/PASSIVE orbs: draws from the player's class pool.
     * For MAP orbs: draws from the current zone's pool.
     * Already-owned powers are always excluded.
     */
    public static List<ShopEffect> generateOrbOffers(OrbType type, King king, Faction playerFaction, String zoneId) {
        Set<String> owned = getOwnedIds(king);

        List<String> pool = new ArrayList<>();
        if (type == OrbType.MAP) {
            pool.addAll(ZONE_POOLS.getOrDefault(zoneId, Collections.emptyList()));
        } else {
            for (Map.Entry<String, PowerDef> entry : REGISTRY.entrySet()) {
                if (playerFaction.equals(entry.getValue().faction)) pool.add(entry.getKey());
            }
        }

        pool.removeIf(owned::contains);
        pool.removeIf(id -> !prerequisitesMet(id, owned));
        Collections.shuffle(pool);

        List<ShopEffect> offers = new ArrayList<>();
        for (int i = 0; i < Math.min(2, pool.size()); i++) {
            ShopEffect e = createEffect(pool.get(i));
            if (e != null) offers.add(e);
        }
        return offers;
    }

    private static boolean prerequisitesMet(String id, Set<String> owned) {
        PowerDef def = REGISTRY.get(id);
        return def == null || owned.containsAll(def.prerequisites);
    }

    private static Set<String> getOwnedIds(Piece piece) {
        Set<String> ids = new HashSet<>();
        if (piece == null) return ids;
        for (ActiveKingPower p  : piece.getActivePowers())  { String id = CLASS_TO_ID.get(p.getClass()); if (id != null) ids.add(id); }
        for (PassiveKingPower p : piece.getPassivePowers()) { String id = CLASS_TO_ID.get(p.getClass()); if (id != null) ids.add(id); }
        for (PreKingPower p     : piece.getPreGamePowers()) { String id = CLASS_TO_ID.get(p.getClass()); if (id != null) ids.add(id); }
        return ids;
    }
}
