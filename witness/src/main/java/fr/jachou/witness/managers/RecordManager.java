package fr.jachou.witness.managers;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CriminalRecord;
import fr.jachou.witness.api.models.PublicZone;
import fr.jachou.witness.storage.StorageProvider;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RecordManager {
    private final WitnessPlugin plugin;
    private final StorageProvider storage;
    private final Map<String, CrimeRecord> crimesByReport = new ConcurrentHashMap<>();
    private final Map<String, PublicZone> zones = new ConcurrentHashMap<>();
    private int nextReportNumber = 1;

    public RecordManager(WitnessPlugin plugin, StorageProvider storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load() {
        crimesByReport.clear();
        for (CrimeRecord crime : storage.loadCrimes()) {
            crimesByReport.put(crime.getReportId(), crime);
        }
        zones.clear();
        zones.putAll(storage.loadZones());
        nextReportNumber = Math.max(1, storage.loadNextReportNumber());
    }

    public void save() {
        try {
            storage.save(new ArrayList<>(crimesByReport.values()), new HashMap<>(zones), nextReportNumber);
        } catch (IOException exception) {
            plugin.getLogger().severe("Unable to save records.yml: " + exception.getMessage());
        }
    }

    public String nextReportId() {
        return String.format("%04d", nextReportNumber++);
    }

    public void addCrime(CrimeRecord record) {
        crimesByReport.put(record.getReportId(), record);
        save();
    }

    public Optional<CrimeRecord> findByReportId(String reportId) {
        return Optional.ofNullable(crimesByReport.get(normalizeReportId(reportId)));
    }

    public CriminalRecord getCriminalRecord(UUID player) {
        CriminalRecord record = new CriminalRecord(player);
        getAllCrimes().stream()
            .filter(crime -> crime.getCriminal().equals(player))
            .sorted(Comparator.comparingLong(CrimeRecord::getCreatedAt).reversed())
            .forEach(record::addCrime);
        return record;
    }

    public List<CrimeRecord> getActiveCrimes(UUID player) {
        long cutoff = System.currentTimeMillis() - expirationMillis();
        return getAllCrimes().stream()
            .filter(crime -> !crime.isPardoned())
            .filter(crime -> crime.getCreatedAt() >= cutoff)
            .filter(crime -> player == null || crime.getCriminal().equals(player))
            .sorted(Comparator.comparingLong(CrimeRecord::getCreatedAt).reversed())
            .toList();
    }

    public List<CrimeRecord> getRecentCrimesNear(org.bukkit.Location location, double radius) {
        if (location == null || location.getWorld() == null) {
            return List.of();
        }
        double radiusSquared = radius * radius;
        return getActiveCrimes(null).stream()
            .filter(crime -> crime.getRawLocation() != null && crime.getRawLocation().getWorld() != null)
            .filter(crime -> crime.getRawLocation().getWorld().equals(location.getWorld()))
            .filter(crime -> crime.getRawLocation().distanceSquared(location) <= radiusSquared)
            .toList();
    }

    public boolean pardonCrime(UUID criminal, String reportId) {
        Optional<CrimeRecord> optional = findByReportId(reportId);
        if (optional.isEmpty() || !optional.get().getCriminal().equals(criminal)) {
            return false;
        }
        optional.get().setPardoned(true);
        save();
        return true;
    }

    public int clearAll(UUID criminal) {
        int count = 0;
        for (CrimeRecord crime : crimesByReport.values()) {
            if (crime.getCriminal().equals(criminal) && !crime.isPardoned()) {
                crime.setPardoned(true);
                count++;
            }
        }
        save();
        return count;
    }

    public List<CrimeRecord> getAllCrimes() {
        return List.copyOf(crimesByReport.values());
    }

    public Map<String, PublicZone> getZones() {
        return Map.copyOf(zones);
    }

    public void putZone(PublicZone zone) {
        zones.put(zone.getName().toLowerCase(), zone);
        save();
    }

    public long expirationMillis() {
        long days = Math.max(1, plugin.getConfig().getLong("witness.crime_expiration_days", 30));
        return days * 24L * 60L * 60L * 1000L;
    }

    private String normalizeReportId(String reportId) {
        return reportId == null ? "" : reportId.replace("#", "");
    }
}
