package fr.jachou.bountyboard.storage;

import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyStatus;
import fr.jachou.bountyboard.api.models.RewardContribution;
import fr.jachou.bountyboard.utils.ItemUtils;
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
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class YamlStorage implements StorageProvider {
    private final JavaPlugin plugin;
    private final File file;

    public YamlStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "bounties.yml");
    }

    @Override
    public List<BountyEntry> loadBounties() {
        YamlConfiguration yaml = loadYaml();
        List<BountyEntry> entries = new ArrayList<>();
        ConfigurationSection root = yaml.getConfigurationSection("bounties");
        if (root == null) {
            return entries;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            try {
                BountyEntry entry = readEntry(id, section);
                entries.add(entry);
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Unable to load bounty " + id + ": " + exception.getMessage());
            }
        }
        return entries;
    }

    @Override
    public Map<UUID, List<ItemStack>> loadMailboxes() {
        YamlConfiguration yaml = loadYaml();
        Map<UUID, List<ItemStack>> mailboxes = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("mailboxes");
        if (root == null) {
            return mailboxes;
        }
        for (String key : root.getKeys(false)) {
            UUID owner = UUID.fromString(key);
            mailboxes.put(owner, readItemList(root, key + ".items"));
        }
        return mailboxes;
    }

    @Override
    public void save(List<BountyEntry> bounties, Map<UUID, List<ItemStack>> mailboxes) throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection bountyRoot = yaml.createSection("bounties");
        for (BountyEntry entry : bounties) {
            writeEntry(bountyRoot.createSection(entry.getId()), entry);
        }
        ConfigurationSection mailboxRoot = yaml.createSection("mailboxes");
        for (Map.Entry<UUID, List<ItemStack>> mailbox : mailboxes.entrySet()) {
            ConfigurationSection section = mailboxRoot.createSection(mailbox.getKey().toString());
            section.set("items", ItemUtils.cloneNonAir(mailbox.getValue()));
        }
        yaml.save(file);
    }

    private YamlConfiguration loadYaml() {
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    private BountyEntry readEntry(String id, ConfigurationSection section) {
        UUID target = UUID.fromString(section.getString("target.uuid"));
        String targetName = section.getString("target.name", "Unknown");
        BountyStatus status = BountyStatus.valueOf(section.getString("status", "PENDING"));
        long createdAt = section.getLong("created_at");
        long expiresAt = section.getLong("expires_at");
        BountyEntry entry = new BountyEntry(id, target, targetName, status, createdAt, expiresAt);
        entry.setBoardLocation(readLocation(section.getConfigurationSection("board")));
        if (section.isString("claimed_by")) {
            entry.markClaimed(UUID.fromString(section.getString("claimed_by")), section.getLong("claimed_at"));
        }

        ConfigurationSection contributions = section.getConfigurationSection("contributors");
        if (contributions != null) {
            for (String key : contributions.getKeys(false)) {
                ConfigurationSection contributor = contributions.getConfigurationSection(key);
                if (contributor == null) {
                    continue;
                }
                entry.addContribution(new RewardContribution(
                    UUID.fromString(contributor.getString("uuid")),
                    contributor.getString("name", "Unknown"),
                    readItemList(contributor, "items"),
                    contributor.getLong("created_at")
                ));
            }
        }
        return entry;
    }

    private void writeEntry(ConfigurationSection section, BountyEntry entry) {
        section.set("target.uuid", entry.getTarget().toString());
        section.set("target.name", entry.getTargetName());
        section.set("status", entry.getStatus().name());
        section.set("created_at", entry.getCreatedAt());
        section.set("expires_at", entry.getExpiresAt());
        writeLocation(section.createSection("board"), entry.getRawBoardLocation());
        if (entry.getClaimedBy() != null) {
            section.set("claimed_by", entry.getClaimedBy().toString());
            section.set("claimed_at", entry.getClaimedAt());
        }
        ConfigurationSection contributors = section.createSection("contributors");
        int index = 0;
        for (RewardContribution contribution : entry.getContributions()) {
            ConfigurationSection contributor = contributors.createSection(String.valueOf(index++));
            contributor.set("uuid", contribution.getPoster().toString());
            contributor.set("name", contribution.getPosterName());
            contributor.set("created_at", contribution.getCreatedAt());
            contributor.set("items", contribution.getReward());
        }
    }

    @SuppressWarnings("unchecked")
    private List<ItemStack> readItemList(ConfigurationSection section, String path) {
        List<ItemStack> items = new ArrayList<>();
        List<?> raw = section.getList(path, List.of());
        for (Object value : raw) {
            if (value instanceof ItemStack item) {
                items.add(item.clone());
            } else if (value instanceof Map<?, ?> map) {
                items.add(ItemStack.deserialize((Map<String, Object>) map));
            }
        }
        return items;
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
