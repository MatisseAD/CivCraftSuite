package fr.jachou.witness.api.events;

import fr.jachou.witness.api.models.CrimeRecord;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class WitnessAddedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID witness;
    private final CrimeRecord crimeRecord;
    private final double distanceFromCrime;
    private boolean cancelled;

    public WitnessAddedEvent(UUID witness, CrimeRecord crimeRecord, double distanceFromCrime) {
        this.witness = witness;
        this.crimeRecord = crimeRecord;
        this.distanceFromCrime = distanceFromCrime;
    }

    public UUID getWitness() {
        return witness;
    }

    public CrimeRecord getCrimeRecord() {
        return crimeRecord;
    }

    public double getDistanceFromCrime() {
        return distanceFromCrime;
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
