package fr.jachou.epitaph.api;

import fr.jachou.epitaph.api.models.DeathRecord;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveContext;
import fr.jachou.epitaph.managers.ContextBuilder;
import fr.jachou.epitaph.managers.GraveManager;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DefaultEpitaphAPI implements EpitaphAPI {
    private final GraveManager graveManager;
    private final ContextBuilder contextBuilder;

    public DefaultEpitaphAPI(GraveManager graveManager, ContextBuilder contextBuilder) {
        this.graveManager = graveManager;
        this.contextBuilder = contextBuilder;
    }

    @Override
    public Optional<Grave> getActiveGrave(UUID playerId) {
        return graveManager.getActiveGrave(playerId);
    }

    @Override
    public List<Grave> getGraveHistory(UUID playerId) {
        return graveManager.getHistory(playerId);
    }

    @Override
    public Collection<Grave> getAllActiveGraves() {
        return graveManager.getActiveGraves();
    }

    @Override
    public Grave spawnGrave(Player player, GraveContext context) {
        return graveManager.createGrave(player, player.getLocation(), context, List.of(), 0);
    }

    @Override
    public boolean removeGrave(UUID graveId, boolean archive) {
        return graveManager.removeGrave(graveId, archive);
    }

    @Override
    public Optional<DeathRecord> getDeathRecord(UUID graveId) {
        return graveManager.getGrave(graveId).map(Grave::toDeathRecord);
    }

    @Override
    public void addContextProvider(GraveContextProvider provider) {
        contextBuilder.addProvider(provider);
    }
}
