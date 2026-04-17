package fr.jachou.tribunal.integrations;

import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class WitnessIntegration {
    private final Plugin plugin;
    private final NamespacedKey reportKey;
    private final NamespacedKey criminalKey;

    public WitnessIntegration(Plugin plugin) {
        this.plugin = plugin;
        this.reportKey = new NamespacedKey(plugin, "report_id");
        this.criminalKey = new NamespacedKey(plugin, "criminal_uuid");
    }

    public boolean isAvailable() {
        return plugin != null && plugin.isEnabled();
    }

    public Optional<String> readReportId(ItemStack item) {
        if (!(item != null && item.getItemMeta() instanceof BookMeta meta)) {
            return Optional.empty();
        }
        return Optional.ofNullable(meta.getPersistentDataContainer().get(reportKey, PersistentDataType.STRING));
    }

    public Optional<String> readCriminalUuid(ItemStack item) {
        if (!(item != null && item.getItemMeta() instanceof BookMeta meta)) {
            return Optional.empty();
        }
        return Optional.ofNullable(meta.getPersistentDataContainer().get(criminalKey, PersistentDataType.STRING));
    }
}
