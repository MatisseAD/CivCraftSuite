package fr.jachou.reputation.api.events;

import fr.jachou.reputation.api.models.ProtectedZone;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ZoneAccessDeniedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final ProtectedZone zone;
    private final int requiredScore;
    private final int playerScore;
    private boolean cancelled;

    public ZoneAccessDeniedEvent(UUID player, ProtectedZone zone, int requiredScore, int playerScore) {
        this.player = player;
        this.zone = zone;
        this.requiredScore = requiredScore;
        this.playerScore = playerScore;
    }

    public UUID getPlayer() {
        return player;
    }

    public ProtectedZone getZone() {
        return zone;
    }

    public int getRequiredScore() {
        return requiredScore;
    }

    public int getPlayerScore() {
        return playerScore;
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
