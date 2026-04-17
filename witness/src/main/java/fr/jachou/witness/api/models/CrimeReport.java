package fr.jachou.witness.api.models;

public class CrimeReport {
    private final CrimeRecord record;

    public CrimeReport(CrimeRecord record) {
        this.record = record;
    }

    public String getReportId() {
        return record.getReportId();
    }

    public CrimeRecord getRecord() {
        return record;
    }
}
