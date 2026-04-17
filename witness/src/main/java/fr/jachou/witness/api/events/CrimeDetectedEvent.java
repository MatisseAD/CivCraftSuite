package fr.jachou.witness.api.events;

import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.WitnessInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class CrimeDetectedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID criminal;
    private final UUID victim;
    private final CrimeType crimeType;
    private final CrimeSeverity severity;
    private final List<WitnessInfo> witnesses;
    private final Location location;
    private boolean cancelled;

    public CrimeDetectedEvent(UUID criminal, UUID victim, CrimeType crimeType, CrimeSeverity severity, List<WitnessInfo> witnesses, Location location) {
        this.criminal = criminal;
        this.victim = victim;
        this.crimeType = crimeType;
        this.severity = severity;
        this.witnesses = new ArrayList<>(witnesses);
        this.location = location == null ? null : location.clone();
    }

    public UUID getCriminal() {
        return criminal;
    }

    public UUID getVictim() {
        return victim;
    }

    public CrimeType getCrimeType() {
        return crimeType;
    }

    public CrimeSeverity getSeverity() {
        return severity;
    }

    public List<WitnessInfo> getWitnesses() {
        return Collections.unmodifiableList(witnesses);
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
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
