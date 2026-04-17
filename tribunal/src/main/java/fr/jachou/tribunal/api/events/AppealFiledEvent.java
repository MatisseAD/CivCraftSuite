package fr.jachou.tribunal.api.events;

import fr.jachou.tribunal.api.models.Trial;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AppealFiledEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Trial originalTrial;
    private final UUID appellant;
    private final long appealDeadline;
    private boolean cancelled;

    public AppealFiledEvent(Trial originalTrial, UUID appellant, long appealDeadline) {
        this.originalTrial = originalTrial;
        this.appellant = appellant;
        this.appealDeadline = appealDeadline;
    }

    public Trial getOriginalTrial() {
        return originalTrial;
    }

    public UUID getAppellant() {
        return appellant;
    }

    public long getAppealDeadline() {
        return appealDeadline;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
