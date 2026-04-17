package fr.jachou.witness.storage;

import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.PublicZone;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class SqliteStorage implements StorageProvider {
    @Override
    public List<CrimeRecord> loadCrimes() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public Map<String, PublicZone> loadZones() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public int loadNextReportNumber() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public void save(List<CrimeRecord> crimes, Map<String, PublicZone> zones, int nextReportNumber) throws IOException {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }
}
