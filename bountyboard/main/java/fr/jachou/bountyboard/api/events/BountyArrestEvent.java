package fr.jachou.bountyboard.api.events;

import fr.jachou.bountyboard.api.models.BountyToken;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class BountyArrestEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID arrester;
    private final UUID target;
    private final BountyToken arrestToken;
    private boolean cancelled;

    public BountyArrestEvent(UUID arrester, UUID target, BountyToken arrestToken) {
        this.arrester = arrester;
        this.target = target;
        this.arrestToken = arrestToken;
    }

    public UUID getArrester() {
        return arrester;
    }

    public UUID getTarget() {
        return target;
    }

    public BountyToken getArrestToken() {
        return arrestToken;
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
