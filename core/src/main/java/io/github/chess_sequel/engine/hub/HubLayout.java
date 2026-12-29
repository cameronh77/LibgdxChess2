package io.github.chess_sequel.engine.hub;

import io.github.chess_sequel.engine.section.Direction;

import java.util.LinkedHashMap;
import java.util.Map;

public class HubLayout {

    public final Map<String, HubRoom> rooms;
    public final HubRoom spawnRoom;
    public HubRoom currentRoom;

    private HubLayout(Map<String, HubRoom> rooms, HubRoom spawnRoom) {
        this.rooms = rooms;
        this.spawnRoom = spawnRoom;
        this.currentRoom = spawnRoom;
    }

    public HubRoom getRoomInDirection(Direction dir) {
        String id = currentRoom.connections.get(dir);
        return id != null ? rooms.get(id) : null;
    }

    /**
     * Builds the fixed hub layout:
     *
     *   [Throne 8×6] ─SOUTH/NORTH─ [Main 10×7] ─EAST─ [Portal-Strategy 5×5]
     *
     * Conflict and Loss are not reachable from the hub. A portal to Conflict is
     * dropped by the Strategy boss on defeat; a portal to Loss is dropped by the
     * Conflict boss on defeat.
     *
     * Spawn tile is the throne position (col=4, row=3) in the throne room.
     */
    public static HubLayout create() {
        // Throne room — spawn one tile in front of the throne (king faces it from the south)
        HubRoom throne = new HubRoom("throne", 8, 6, 4, 3, null);
        throne.doors.add(Direction.SOUTH);
        throne.connections.put(Direction.SOUTH, "main");

        // Main room — connects to throne and strategy only
        HubRoom main = new HubRoom("main", 10, 7, -1, -1, null);
        main.doors.add(Direction.NORTH);
        main.doors.add(Direction.EAST);
        main.connections.put(Direction.NORTH, "throne");
        main.connections.put(Direction.EAST,  "portal-strategy");

        // Strategy portal room — the only section directly accessible from the hub
        HubRoom portalStrategy = new HubRoom("portal-strategy", 5, 5, -1, -1, "strategy");
        portalStrategy.doors.add(Direction.WEST);
        portalStrategy.connections.put(Direction.WEST, "main");

        Map<String, HubRoom> rooms = new LinkedHashMap<>();
        rooms.put(throne.id, throne);
        rooms.put(main.id, main);
        rooms.put(portalStrategy.id, portalStrategy);

        return new HubLayout(rooms, throne);
    }
}
