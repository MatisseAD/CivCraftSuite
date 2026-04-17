package fr.jachou.reputation.api.events;

import fr.jachou.reputation.api.models.ReputationTier;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TierChangeEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final ReputationTier oldTier;
    private final ReputationTier newTier;
    private final Direction direction;
    private boolean cancelled;

    public TierChangeEvent(UUID player, ReputationTier oldTier, ReputationTier newTier, Direction direction) {
        this.player = player;
        this.oldTier = oldTier;
        this.newTier = newTier;
        this.direction = direction;
    }

    public UUID getPlayer() {
        return player;
    }

    public ReputationTier getOldTier() {
        return oldTier;
    }

    public ReputationTier getNewTier() {
        return newTier;
    }

    public Direction getDirection() {
        return direction;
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

    public enum Direction {
        UP,
        DOWN,
        STABLE
    }
}
