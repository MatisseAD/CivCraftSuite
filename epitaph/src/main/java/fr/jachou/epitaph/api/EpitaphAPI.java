package fr.jachou.epitaph.api;

import fr.jachou.epitaph.api.models.DeathRecord;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveContext;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EpitaphAPI {
    Optional<Grave> getActiveGrave(UUID playerId);

    List<Grave> getGraveHistory(UUID playerId);

    Collection<Grave> getAllActiveGraves();

    Grave spawnGrave(Player player, GraveContext context);

    boolean removeGrave(UUID graveId, boolean archive);

    Optional<DeathRecord> getDeathRecord(UUID graveId);

    void addContextProvider(GraveContextProvider provider);
}
