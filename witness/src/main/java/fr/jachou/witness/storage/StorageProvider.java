package fr.jachou.witness.storage;

import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.PublicZone;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface StorageProvider {
    List<CrimeRecord> loadCrimes();

    Map<String, PublicZone> loadZones();

    int loadNextReportNumber();

    void save(List<CrimeRecord> crimes, Map<String, PublicZone> zones, int nextReportNumber) throws IOException;
}
