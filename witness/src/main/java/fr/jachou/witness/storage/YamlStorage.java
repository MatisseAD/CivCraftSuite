package fr.jachou.witness.storage;

import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import fr.jachou.witness.api.models.PublicZone;
import fr.jachou.witness.api.models.WitnessInfo;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class YamlStorage implements StorageProvider {
    private final JavaPlugin plugin;
    private final File file;

    public YamlStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "records.yml");
    }

    @Override
    public List<CrimeRecord> loadCrimes() {
        YamlConfiguration yaml = loadYaml();
        List<CrimeRecord> crimes = new ArrayList<>();
        ConfigurationSection root = yaml.getConfigurationSection("crimes");
        if (root == null) {
            return crimes;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            try {
                crimes.add(readCrime(section));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Unable to load Witness report " + id + ": " + exception.getMessage());
            }
        }
        return crimes;
    }

    @Override
    public Map<String, PublicZone> loadZones() {
        YamlConfiguration yaml = loadYaml();
        Map<String, PublicZone> zones = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("zones");
        if (root == null) {
            return zones;
        }
        for (String name : root.getKeys(false)) {
            Location location = readLocation(root.getConfigurationSection(name + ".location"));
            if (location != null) {
                zones.put(name.toLowerCase(), new PublicZone(name, location));
            }
        }
        return zones;
    }

    @Override
    public int loadNextReportNumber() {
        return loadYaml().getInt("next_report_number", 1);
    }

    @Override
    public void save(List<CrimeRecord> crimes, Map<String, PublicZone> zones, int nextReportNumber) throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("next_report_number", nextReportNumber);
        ConfigurationSection crimeRoot = yaml.createSection("crimes");
        for (CrimeRecord crime : crimes) {
            writeCrime(crimeRoot.createSection(crime.getReportId()), crime);
        }
        ConfigurationSection zoneRoot = yaml.createSection("zones");
        for (PublicZone zone : zones.values()) {
            ConfigurationSection section = zoneRoot.createSection(zone.getName());
            writeLocation(section.createSection("location"), zone.getRawLocation());
        }
        yaml.save(file);
    }

    private CrimeRecord readCrime(ConfigurationSection section) {
        List<WitnessInfo> witnesses = new ArrayList<>();
        ConfigurationSection witnessSection = section.getConfigurationSection("witnesses");
        if (witnessSection != null) {
            for (String key : witnessSection.getKeys(false)) {
                ConfigurationSection current = witnessSection.getConfigurationSection(key);
                if (current != null) {
                    witnesses.add(new WitnessInfo(
                        UUID.fromString(current.getString("uuid")),
                        current.getString("name", "Unknown"),
                        current.getDouble("distance")
                    ));
                }
            }
        }
        CrimeRecord record = new CrimeRecord(
            section.getName(),
            UUID.fromString(section.getString("criminal.uuid")),
            section.getString("criminal.name", "Unknown"),
            section.isString("victim.uuid") ? UUID.fromString(section.getString("victim.uuid")) : null,
            section.getString("victim.name", "Aucune"),
            CrimeType.valueOf(section.getString("type")),
            CrimeSeverity.valueOf(section.getString("severity")),
            readLocation(section.getConfigurationSection("location")),
            section.getLong("created_at"),
            witnesses
        );
        record.setPardoned(section.getBoolean("pardoned", false));
        record.setStatus(section.getString("status", "NON JUGE"));
        return record;
    }

    private void writeCrime(ConfigurationSection section, CrimeRecord record) {
        section.set("criminal.uuid", record.getCriminal().toString());
        section.set("criminal.name", record.getCriminalName());
        if (record.getVictim() != null) {
            section.set("victim.uuid", record.getVictim().toString());
        }
        section.set("victim.name", record.getVictimName());
        section.set("type", record.getCrimeType().name());
        section.set("severity", record.getSeverity().name());
        section.set("created_at", record.getCreatedAt());
        section.set("pardoned", record.isPardoned());
        section.set("status", record.getStatus());
        writeLocation(section.createSection("location"), record.getRawLocation());
        ConfigurationSection witnesses = section.createSection("witnesses");
        int index = 0;
        for (WitnessInfo witness : record.getWitnesses()) {
            ConfigurationSection current = witnesses.createSection(String.valueOf(index++));
            current.set("uuid", witness.getUniqueId().toString());
            current.set("name", witness.getName());
            current.set("distance", witness.getDistance());
        }
    }

    private YamlConfiguration loadYaml() {
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    private void writeLocation(ConfigurationSection section, Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        section.set("world", location.getWorld().getName());
        section.set("x", location.getBlockX());
        section.set("y", location.getBlockY());
        section.set("z", location.getBlockZ());
    }

    private Location readLocation(ConfigurationSection section) {
        if (section == null || !section.isString("world")) {
            return null;
        }
        World world = Bukkit.getWorld(section.getString("world"));
        if (world == null) {
            return null;
        }
        return new Location(world, section.getInt("x"), section.getInt("y"), section.getInt("z"));
    }
}
