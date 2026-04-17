package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.ReputationTier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;

public class TierManager {
    private final ReputationPlugin plugin;
    private final List<ReputationTier> tiers = new ArrayList<>();

    public TierManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        tiers.clear();
        ConfigurationSection root = plugin.getTiersConfig().getConfigurationSection("tiers");
        if (root == null) {
            tiers.add(defaultTier());
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            tiers.add(new ReputationTier(
                id,
                section.getInt("min_score"),
                section.getString("display_name", id),
                section.getString("prefix", "[" + id + "]"),
                parseColor(section.getString("nametag_color", "WHITE")),
                section.getBoolean("hide_if_neutral", false),
                section.getBoolean("auto_bounty", false),
                section.getBoolean("announce_on_join", false),
                section.getString("effects.particles", section.getString("particle", "")),
                section.getString("effects.sound", section.getString("sound", ""))
            ));
        }
        tiers.sort(Comparator.comparingInt(ReputationTier::getMinScore).reversed());
        if (tiers.isEmpty()) {
            tiers.add(defaultTier());
        }
    }

    public ReputationTier getTier(int score) {
        return tiers.stream()
            .filter(tier -> score >= tier.getMinScore())
            .findFirst()
            .orElseGet(this::defaultTier);
    }

    public Optional<ReputationTier> findById(String id) {
        return tiers.stream().filter(tier -> tier.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<ReputationTier> getTiers() {
        return List.copyOf(tiers);
    }

    private ChatColor parseColor(String value) {
        try {
            return ChatColor.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return ChatColor.WHITE;
        }
    }

    private ReputationTier defaultTier() {
        return new ReputationTier("neutre", 0, "Neutre", "&7[Neutre]", ChatColor.GRAY, true, false, false, "", "");
    }
}
