package fr.jachou.witness.api.events;

import fr.jachou.witness.api.models.CrimeReport;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.WitnessInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ReportCreatedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final CrimeReport report;
    private final UUID criminal;
    private final List<WitnessInfo> witnesses;
    private final CrimeType crimeType;

    public ReportCreatedEvent(CrimeReport report, UUID criminal, List<WitnessInfo> witnesses, CrimeType crimeType) {
        this.report = report;
        this.criminal = criminal;
        this.witnesses = new ArrayList<>(witnesses);
        this.crimeType = crimeType;
    }

    public CrimeReport getReport() {
        return report;
    }

    public UUID getCriminal() {
        return criminal;
    }

    public List<WitnessInfo> getWitnesses() {
        return Collections.unmodifiableList(witnesses);
    }

    public CrimeType getCrimeType() {
        return crimeType;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
