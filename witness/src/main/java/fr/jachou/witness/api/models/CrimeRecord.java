package fr.jachou.witness.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;

public class CrimeRecord {
    private final String reportId;
    private final UUID criminal;
    private final String criminalName;
    private final UUID victim;
    private final String victimName;
    private final CrimeType crimeType;
    private final CrimeSeverity severity;
    private final Location location;
    private final long createdAt;
    private final List<WitnessInfo> witnesses;
    private boolean pardoned;
    private String status = "NON JUGE";

    public CrimeRecord(
        String reportId,
        UUID criminal,
        String criminalName,
        UUID victim,
        String victimName,
        CrimeType crimeType,
        CrimeSeverity severity,
        Location location,
        long createdAt,
        List<WitnessInfo> witnesses
    ) {
        this.reportId = reportId;
        this.criminal = criminal;
        this.criminalName = criminalName;
        this.victim = victim;
        this.victimName = victimName;
        this.crimeType = crimeType;
        this.severity = severity;
        this.location = location == null ? null : location.clone();
        this.createdAt = createdAt;
        this.witnesses = new ArrayList<>(witnesses);
    }

    public String getReportId() {
        return reportId;
    }

    public UUID getCriminal() {
        return criminal;
    }

    public String getCriminalName() {
        return criminalName;
    }

    public UUID getVictim() {
        return victim;
    }

    public String getVictimName() {
        return victimName;
    }

    public CrimeType getCrimeType() {
        return crimeType;
    }

    public CrimeSeverity getSeverity() {
        return severity;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public Location getRawLocation() {
        return location;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public List<WitnessInfo> getWitnesses() {
        return Collections.unmodifiableList(witnesses);
    }

    public int getWitnessCount() {
        return witnesses.size();
    }

    public boolean isPardoned() {
        return pardoned;
    }

    public void setPardoned(boolean pardoned) {
        this.pardoned = pardoned;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
