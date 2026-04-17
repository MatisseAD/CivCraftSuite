package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.TribunalRoom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.Location;

public class RoomManager {
    private final TribunalPlugin plugin;
    private final List<TribunalRoom> rooms = new ArrayList<>();

    public RoomManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(List<TribunalRoom> loadedRooms) {
        rooms.clear();
        rooms.addAll(loadedRooms);
    }

    public TribunalRoom createRoom(String name, Location center) {
        TribunalRoom room = new TribunalRoom(name.toLowerCase(), name, center, center, center, center);
        rooms.removeIf(existing -> existing.getId().equalsIgnoreCase(room.getId()));
        rooms.add(room);
        plugin.getTrialManager().save();
        return room;
    }

    public Optional<TribunalRoom> firstRoom() {
        return rooms.stream().findFirst();
    }

    public List<TribunalRoom> getRooms() {
        return List.copyOf(rooms);
    }
}
