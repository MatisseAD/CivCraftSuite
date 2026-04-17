package fr.jachou.reputation.api.events;

import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ReputationChangeEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final int oldScore;
    private int newScore;
    private final int delta;
    private final String reason;
    private final String source;
    private boolean cancelled;

    public ReputationChangeEvent(UUID player, int oldScore, int newScore, int delta, String reason, String source) {
        this.player = player;
        this.oldScore = oldScore;
        this.newScore = newScore;
        this.delta = delta;
        this.reason = reason;
        this.source = source;
    }

    public UUID getPlayer() {
        return player;
    }

    public int getOldScore() {
        return oldScore;
    }

    public int getNewScore() {
        return newScore;
    }

    public void setNewScore(int newScore) {
        this.newScore = newScore;
    }

    public int getDelta() {
        return delta;
    }

    public String getReason() {
        return reason;
    }

    public String getSource() {
        return source;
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
