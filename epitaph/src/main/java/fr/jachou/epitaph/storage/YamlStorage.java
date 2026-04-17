package fr.jachou.epitaph.storage;

import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveState;
import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class YamlStorage implements StorageProvider {
    private final JavaPlugin plugin;
    private final File file;

    public YamlStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "graves.yml");
    }

    @Override
    public List<Grave> loadGraves() {
        if (!file.exists()) {
            return List.of();
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("graves");
        if (root == null) {
            return List.of();
        }

        List<Grave> graves = new ArrayList<>();
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            try {
                Grave grave = readGrave(UUID.fromString(key), section);
                if (grave != null) {
                    graves.add(grave);
                }
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().log(Level.WARNING, "Invalid grave id in graves.yml: " + key, exception);
            }
        }
        return graves;
    }

    @Override
    public void saveGraves(Collection<Grave> graves) {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection root = yaml.createSection("graves");
        for (Grave grave : graves) {
            ConfigurationSection section = root.createSection(grave.getId().toString());
            writeGrave(section, grave);
        }
        try {
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Unable to save graves.yml", exception);
        }
    }

    private Grave readGrave(UUID id, ConfigurationSection section) {
        UUID ownerId = UUID.fromString(section.getString("owner_id"));
        Grave grave = new Grave(id, ownerId, section.getString("owner_name", "Unknown"));
        grave.setCreatedAt(Instant.ofEpochMilli(section.getLong("created_at", System.currentTimeMillis())));
        long chestExpires = section.getLong("chest_expires_at", 0L);
        if (chestExpires > 0L) {
            grave.setChestExpiresAt(Instant.ofEpochMilli(chestExpires));
        }
        grave.setState(GraveState.valueOf(section.getString("state", GraveState.FRESH.name())));
        grave.setDeathCause(section.getString("death_cause", "Inconnue"));
        grave.setLastWords(section.getString("last_words", ""));
        grave.setContextLines(section.getStringList("context_lines"));
        grave.setXpBottles(section.getInt("xp_bottles", 0));
        grave.setArchived(section.getBoolean("archived", false));
        grave.setJudicial(section.getBoolean("judicial", false));
        grave.setPermanent(section.getBoolean("permanent", false));
        grave.setChestExpired(section.getBoolean("chest_expired", false));

        Location location = LocationUtil.read(section.getConfigurationSection("location"));
        if (location == null) {
            return null;
        }
        grave.setLocation(location);
        grave.setSignLocation(LocationUtil.read(section.getConfigurationSection("sign_location")));
        grave.setChestLocation(LocationUtil.read(section.getConfigurationSection("chest_location")));

        String armorStandId = section.getString("armor_stand_id", "");
        if (!armorStandId.isBlank()) {
            grave.setArmorStandId(UUID.fromString(armorStandId));
        }

        List<ItemStack> items = new ArrayList<>();
        List<?> stored = section.getList("items", List.of());
        for (Object value : stored) {
            if (value instanceof ItemStack itemStack) {
                items.add(itemStack.clone());
            }
        }
        grave.setStoredItems(items);
        return grave;
    }

    private void writeGrave(ConfigurationSection section, Grave grave) {
        section.set("owner_id", grave.getOwnerId().toString());
        section.set("owner_name", grave.getOwnerName());
        section.set("created_at", grave.getCreatedAt().toEpochMilli());
        section.set("chest_expires_at", grave.getChestExpiresAt() == null ? 0L : grave.getChestExpiresAt().toEpochMilli());
        section.set("state", grave.getState().name());
        section.set("death_cause", grave.getDeathCause());
        section.set("last_words", grave.getLastWords());
        section.set("context_lines", grave.getContextLines());
        section.set("xp_bottles", grave.getXpBottles());
        section.set("archived", grave.isArchived());
        section.set("judicial", grave.isJudicial());
        section.set("permanent", grave.isPermanent());
        section.set("chest_expired", grave.isChestExpired());
        section.set("armor_stand_id", grave.getArmorStandId() == null ? "" : grave.getArmorStandId().toString());
        section.set("items", grave.getStoredItems());

        LocationUtil.write(section.createSection("location"), grave.getLocation());
        if (grave.getSignLocation() != null) {
            LocationUtil.write(section.createSection("sign_location"), grave.getSignLocation());
        }
        if (grave.getChestLocation() != null) {
            LocationUtil.write(section.createSection("chest_location"), grave.getChestLocation());
        }
    }
}
