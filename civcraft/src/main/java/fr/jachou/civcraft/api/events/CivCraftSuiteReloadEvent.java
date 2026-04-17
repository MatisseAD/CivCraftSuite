package fr.jachou.civcraft.api.events;

import fr.jachou.civcraft.api.models.ReloadResult;
import fr.jachou.civcraft.api.models.SuiteSnapshot;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

public class CivCraftSuiteReloadEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final List<ReloadResult> results;
    private final SuiteSnapshot snapshot;

    public CivCraftSuiteReloadEvent(List<ReloadResult> results, SuiteSnapshot snapshot) {
        this.results = List.copyOf(results);
        this.snapshot = snapshot;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public List<ReloadResult> getResults() {
        return results;
    }

    public SuiteSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
