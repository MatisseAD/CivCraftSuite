package fr.jachou.witness.api.events;

import fr.jachou.witness.api.models.WitnessInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class BraveryReportEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID hero;
    private final UUID savedPlayer;
    private final Location location;
    private final List<WitnessInfo> witnesses;
    private boolean cancelled;

    public BraveryReportEvent(UUID hero, UUID savedPlayer, Location location, List<WitnessInfo> witnesses) {
        this.hero = hero;
        this.savedPlayer = savedPlayer;
        this.location = location == null ? null : location.clone();
        this.witnesses = new ArrayList<>(witnesses);
    }

    public UUID getHero() {
        return hero;
    }

    public UUID getSavedPlayer() {
        return savedPlayer;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public List<WitnessInfo> getWitnesses() {
        return Collections.unmodifiableList(witnesses);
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
