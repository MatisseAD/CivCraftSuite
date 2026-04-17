package fr.jachou.witness.api;

import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.CriminalRecord;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;

public interface WitnessAPI {
    CriminalRecord getCriminalRecord(UUID player);

    List<CrimeRecord> getActiveCrimes(UUID player);

    boolean hasCrime(UUID player, CrimeSeverity severity);

    CrimeRecord registerCrime(UUID criminal, UUID victim, CrimeType type, Location location);

    boolean pardonCrime(UUID criminal, String reportId);

    int getWitnessCount(String reportId);
}
