package io.github.chess_sequel.engine.pieces.factories;

import io.github.chess_sequel.engine.interactables.BombItem;
import io.github.chess_sequel.engine.interactables.ConsumableItem;
import io.github.chess_sequel.engine.interactables.ConsumableItemEffect;
import io.github.chess_sequel.engine.interactables.EssenceItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry for consumable items. Items with no zone restriction appear in all shops;
 * items registered with zone tags only appear in shops belonging to those zones.
 */
public class ConsumableFactory {

    private static final class ConsumableEntry {
        final Supplier<ConsumableItem> supplier;
        final List<String> zones;

        ConsumableEntry(Supplier<ConsumableItem> supplier, List<String> zones) {
            this.supplier = supplier;
            this.zones = zones;
        }
    }

    private static final Map<String, ConsumableEntry> REGISTRY = new LinkedHashMap<>();

    static {
        register("item-bomb",           BombItem::new);
        register("item-essence-horse",  () -> new EssenceItem("horse"));
        register("item-essence-queen",  () -> new EssenceItem("queen"));
        register("item-essence-bishop", () -> new EssenceItem("bishop"));
        register("item-essence-rook",   () -> new EssenceItem("rook"));
    }

    /** Registers a consumable with no zone restriction — eligible to appear everywhere. */
    public static void register(String id, Supplier<ConsumableItem> supplier, String... zones) {
        REGISTRY.put(id, new ConsumableEntry(supplier, zones.length > 0 ? Arrays.asList(zones) : null));
    }

    /** Creates a consumable effect by exact string ID, or {@code null} if unrecognised. */
    public static ConsumableItemEffect create(String id) {
        ConsumableEntry entry = REGISTRY.get(id);
        return entry != null ? new ConsumableItemEffect(entry.supplier.get()) : null;
    }

    /** Returns a random consumable eligible for the given zone. */
    public static ConsumableItemEffect random(String zone) {
        List<ConsumableEntry> eligible = new ArrayList<>();
        for (ConsumableEntry e : REGISTRY.values()) {
            if (e.zones == null || e.zones.contains(zone)) eligible.add(e);
        }
        if (eligible.isEmpty()) return null;
        return new ConsumableItemEffect(eligible.get((int)(Math.random() * eligible.size())).supplier.get());
    }
}
