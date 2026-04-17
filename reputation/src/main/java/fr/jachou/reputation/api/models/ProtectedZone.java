package fr.jachou.reputation.api.models;

import org.bukkit.Location;

public class ProtectedZone {
    private final String id;
    private final String worldName;
    private final int chunkX;
    private final int chunkZ;
    private final int requiredScore;

    public ProtectedZone(String id, String worldName, int chunkX, int chunkZ, int requiredScore) {
        this.id = id;
        this.worldName = worldName;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.requiredScore = requiredScore;
    }

    public static ProtectedZone fromLocation(Location location, int requiredScore) {
        String id = zoneId(location);
        return new ProtectedZone(id, location.getWorld().getName(), location.getChunk().getX(), location.getChunk().getZ(), requiredScore);
    }

    public static String zoneId(Location location) {
        return location.getWorld().getName() + ":" + location.getChunk().getX() + ":" + location.getChunk().getZ();
    }

    public String getId() {
        return id;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public int getRequiredScore() {
        return requiredScore;
    }
}
