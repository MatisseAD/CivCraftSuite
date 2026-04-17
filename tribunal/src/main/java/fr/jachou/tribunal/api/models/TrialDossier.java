package fr.jachou.tribunal.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class TrialDossier {
    private final String id;
    private final UUID plaintiff;
    private final String plaintiffName;
    private final UUID accused;
    private final String accusedName;
    private final List<String> witnessReports;
    private final List<String> arrestTokens;
    private final List<String> braveryReports;
    private final long filedAt;
    private final long convocationDeadline;

    public TrialDossier(
        String id,
        UUID plaintiff,
        String plaintiffName,
        UUID accused,
        String accusedName,
        List<String> witnessReports,
        List<String> arrestTokens,
        List<String> braveryReports,
        long filedAt,
        long convocationDeadline
    ) {
        this.id = id;
        this.plaintiff = plaintiff;
        this.plaintiffName = plaintiffName;
        this.accused = accused;
        this.accusedName = accusedName;
        this.witnessReports = new ArrayList<>(witnessReports);
        this.arrestTokens = new ArrayList<>(arrestTokens);
        this.braveryReports = new ArrayList<>(braveryReports);
        this.filedAt = filedAt;
        this.convocationDeadline = convocationDeadline;
    }

    public String getId() {
        return id;
    }

    public UUID getPlaintiff() {
        return plaintiff;
    }

    public String getPlaintiffName() {
        return plaintiffName;
    }

    public UUID getAccused() {
        return accused;
    }

    public String getAccusedName() {
        return accusedName;
    }

    public List<String> getWitnessReports() {
        return Collections.unmodifiableList(witnessReports);
    }

    public List<String> getArrestTokens() {
        return Collections.unmodifiableList(arrestTokens);
    }

    public List<String> getBraveryReports() {
        return Collections.unmodifiableList(braveryReports);
    }

    public long getFiledAt() {
        return filedAt;
    }

    public long getConvocationDeadline() {
        return convocationDeadline;
    }
}
