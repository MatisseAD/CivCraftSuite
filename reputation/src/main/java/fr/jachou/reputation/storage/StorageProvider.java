package fr.jachou.reputation.storage;

import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ProtectedZone;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public interface StorageProvider {
    Map<UUID, PlayerReputation> loadPlayers();

    Map<String, ProtectedZone> loadZones();

    void save(Map<UUID, PlayerReputation> players, Map<String, ProtectedZone> zones) throws IOException;
}
