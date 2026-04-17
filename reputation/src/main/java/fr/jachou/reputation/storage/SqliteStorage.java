package fr.jachou.reputation.storage;

import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ProtectedZone;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class SqliteStorage implements StorageProvider {
    @Override
    public Map<UUID, PlayerReputation> loadPlayers() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public Map<String, ProtectedZone> loadZones() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public void save(Map<UUID, PlayerReputation> players, Map<String, ProtectedZone> zones) throws IOException {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }
}
