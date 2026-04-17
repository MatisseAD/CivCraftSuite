package fr.jachou.witness.api;

import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.CriminalRecord;
import fr.jachou.witness.managers.CrimeManager;
import fr.jachou.witness.managers.RecordManager;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class DefaultWitnessAPI implements WitnessAPI {
    private final CrimeManager crimeManager;
    private final RecordManager recordManager;

    public DefaultWitnessAPI(CrimeManager crimeManager, RecordManager recordManager) {
        this.crimeManager = crimeManager;
        this.recordManager = recordManager;
    }

    @Override
    public CriminalRecord getCriminalRecord(UUID player) {
        return recordManager.getCriminalRecord(player);
    }

    @Override
    public List<CrimeRecord> getActiveCrimes(UUID player) {
        return recordManager.getActiveCrimes(player);
    }

    @Override
    public boolean hasCrime(UUID player, CrimeSeverity severity) {
        return recordManager.getActiveCrimes(player).stream()
            .anyMatch(record -> record.getSeverity().getWeight() >= severity.getWeight());
    }

    @Override
    public CrimeRecord registerCrime(UUID criminal, UUID victim, CrimeType type, Location location) {
        Player criminalPlayer = Bukkit.getPlayer(criminal);
        if (criminalPlayer == null) {
            return null;
        }
        return crimeManager.detectCrime(criminalPlayer, victim, nameOf(victim), type, location, null);
    }

    @Override
    public boolean pardonCrime(UUID criminal, String reportId) {
        return recordManager.pardonCrime(criminal, reportId);
    }

    @Override
    public int getWitnessCount(String reportId) {
        return recordManager.findByReportId(reportId).map(CrimeRecord::getWitnessCount).orElse(0);
    }

    private String nameOf(UUID uniqueId) {
        if (uniqueId == null) {
            return "Aucune";
        }
        String name = Bukkit.getOfflinePlayer(uniqueId).getName();
        return name == null ? uniqueId.toString() : name;
    }
}
