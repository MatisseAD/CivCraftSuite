package fr.jachou.civcraft.api.events;

import fr.jachou.civcraft.api.models.CivCraftModule;
import fr.jachou.civcraft.api.models.ModuleStatus;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class CivCraftModuleStatusChangeEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final CivCraftModule module;
    private final ModuleStatus previousStatus;
    private final ModuleStatus newStatus;

    public CivCraftModuleStatusChangeEvent(CivCraftModule module, ModuleStatus previousStatus, ModuleStatus newStatus) {
        this.module = module;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public CivCraftModule getModule() {
        return module;
    }

    public ModuleStatus getPreviousStatus() {
        return previousStatus;
    }

    public ModuleStatus getNewStatus() {
        return newStatus;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
