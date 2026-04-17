package fr.jachou.witness.managers;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.events.CrimeDetectedEvent;
import fr.jachou.witness.api.events.WitnessAddedEvent;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.WitnessInfo;
import fr.jachou.witness.utils.LocationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class CrimeManager {
    private final WitnessPlugin plugin;
    private final WitnessDetector witnessDetector;

    public CrimeManager(WitnessPlugin plugin, WitnessDetector witnessDetector) {
        this.plugin = plugin;
        this.witnessDetector = witnessDetector;
    }

    public CrimeRecord detectCrime(Player criminal, UUID victim, String victimName, CrimeType type, Location location, CrimeSeverity severityOverride) {
        if (criminal == null || criminal.hasPermission("witness.notarget") || !isCrimeEnabled(type)) {
            return null;
        }
        Location scene = location == null ? criminal.getLocation() : location.clone();
        List<WitnessInfo> detectedWitnesses = witnessDetector.findWitnesses(criminal, scene);
        int minimumWitnesses = Math.max(1, plugin.getConfig().getInt("witness.min_witnesses", 1));
        if (detectedWitnesses.size() < minimumWitnesses) {
            return null;
        }

        CrimeSeverity severity = severityOverride == null ? severityOf(type) : severityOverride;
        CrimeDetectedEvent detectedEvent = new CrimeDetectedEvent(criminal.getUniqueId(), victim, type, severity, detectedWitnesses, scene);
        Bukkit.getPluginManager().callEvent(detectedEvent);
        if (detectedEvent.isCancelled()) {
            return null;
        }

        List<WitnessInfo> acceptedWitnesses = new ArrayList<>();
        CrimeRecord preview = buildRecord(plugin.getRecordManager().nextReportId(), criminal, victim, victimName, type, severity, scene, detectedWitnesses);
        for (WitnessInfo witness : detectedWitnesses) {
            WitnessAddedEvent witnessEvent = new WitnessAddedEvent(witness.getUniqueId(), preview, witness.getDistance());
            Bukkit.getPluginManager().callEvent(witnessEvent);
            if (!witnessEvent.isCancelled()) {
                acceptedWitnesses.add(witness);
            }
        }
        if (acceptedWitnesses.size() < minimumWitnesses) {
            return null;
        }

        CrimeRecord record = buildRecord(preview.getReportId(), criminal, victim, victimName, type, severity, scene, acceptedWitnesses);
        plugin.getRecordManager().addCrime(record);
        plugin.getReportManager().distributeReports(record);
        plugin.getZoneManager().createNotice(record);
        notifyPlayers(record);
        plugin.getIntegrationManager().afterCrimeRecorded(record, reputationPenalty(type));
        return record;
    }

    public boolean isCrimeEnabled(CrimeType type) {
        return crimeTypes().getBoolean("crime-types." + type.getKey() + ".enabled", false);
    }

    public CrimeSeverity severityOf(CrimeType type) {
        String value = crimeTypes().getString("crime-types." + type.getKey() + ".severity", "MINOR");
        try {
            return CrimeSeverity.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return CrimeSeverity.MINOR;
        }
    }

    public int reputationPenalty(CrimeType type) {
        return crimeTypes().getInt("crime-types." + type.getKey() + ".reputation_penalty", 0);
    }

    public double assaultMinDamage() {
        return crimeTypes().getDouble("crime-types.assault.min_damage", 6.0);
    }

    public long assaultCooldownMillis() {
        long seconds = Math.max(1, crimeTypes().getLong("crime-types.assault.cooldown_seconds", 30));
        return seconds * 1000L;
    }

    private CrimeRecord buildRecord(
        String reportId,
        Player criminal,
        UUID victim,
        String victimName,
        CrimeType type,
        CrimeSeverity severity,
        Location scene,
        List<WitnessInfo> witnesses
    ) {
        return new CrimeRecord(
            reportId,
            criminal.getUniqueId(),
            criminal.getName(),
            victim,
            victimName == null ? "Aucune" : victimName,
            type,
            severity,
            scene,
            System.currentTimeMillis(),
            witnesses
        );
    }

    private void notifyPlayers(CrimeRecord record) {
        String witnessNames = record.getWitnesses().stream().map(WitnessInfo::getName).collect(Collectors.joining(", "));
        for (WitnessInfo witnessInfo : record.getWitnesses()) {
            Player witness = Bukkit.getPlayer(witnessInfo.getUniqueId());
            if (witness == null) {
                continue;
            }
            plugin.getMessages().send(witness, "crime.witness", placeholders(record, witnessNames));
            witness.playSound(witness.getLocation(), record.getSeverity() == CrimeSeverity.GRAVE ? Sound.BLOCK_BELL_USE : Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.0f);
        }

        Player criminal = Bukkit.getPlayer(record.getCriminal());
        if (criminal != null) {
            plugin.getMessages().send(criminal,
                plugin.getConfig().getBoolean("witness.reveal_witnesses", false) ? "crime.criminal-revealed" : "crime.criminal-hidden",
                placeholders(record, witnessNames));
        }

        if (record.getVictim() != null) {
            Player victim = Bukkit.getPlayer(record.getVictim());
            if (victim != null) {
                plugin.getMessages().send(victim, "crime.victim", placeholders(record, witnessNames));
            }
        }

        double alertRadius = Math.max(1.0, plugin.getConfig().getDouble("witness.alert_radius", 50.0));
        double alertRadiusSquared = alertRadius * alertRadius;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission("witness.alert")) {
                continue;
            }
            Location location = record.getRawLocation();
            if (location != null
                && location.getWorld() != null
                && player.getWorld().equals(location.getWorld())
                && player.getLocation().distanceSquared(location) <= alertRadiusSquared) {
                plugin.getMessages().send(player, "crime.alert", placeholders(record, witnessNames));
            }
        }
    }

    private Map<String, String> placeholders(CrimeRecord record, String witnessNames) {
        return Map.of(
            "report_id", record.getReportId(),
            "criminal", record.getCriminalName(),
            "victim", record.getVictimName(),
            "crime_type", record.getCrimeType().getDisplayName(),
            "severity", record.getSeverity().name(),
            "location", LocationUtil.format(record.getRawLocation()),
            "status", record.getStatus(),
            "witnesses", witnessNames.isBlank() ? "anonymes" : witnessNames
        );
    }

    private FileConfiguration crimeTypes() {
        return plugin.getCrimeTypes();
    }
}
