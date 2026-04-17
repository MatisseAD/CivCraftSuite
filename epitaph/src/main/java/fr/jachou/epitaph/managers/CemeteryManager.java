package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.utils.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

public class CemeteryManager {
    private final JavaPlugin plugin;

    public CemeteryManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isEnabled() {
        return plugin.getConfig().getBoolean("cemetery.enabled", false);
    }

    public boolean shouldAutoRelocate() {
        return isEnabled() && plugin.getConfig().getBoolean("cemetery.auto_relocate", false);
    }

    public void setBase(Location location) {
        FileConfiguration config = plugin.getConfig();
        config.set("cemetery.location", null);
        LocationUtil.write(config.createSection("cemetery.location"), location);
        plugin.saveConfig();
    }

    public Optional<Location> getBase() {
        return Optional.ofNullable(LocationUtil.read(plugin.getConfig().getConfigurationSection("cemetery.location")));
    }

    public Location nextLocation(int index) {
        Location base = getBase().orElse(null);
        if (base == null) {
            return null;
        }
        int spacing = Math.max(2, plugin.getConfig().getInt("cemetery.grave_spacing", 4));
        int col = index % 10;
        int row = index / 10;
        return base.clone().add(col * spacing, 0, row * spacing);
    }

    public String describe() {
        return getBase().map(LocationUtil::display).orElse("n/a");
    }
}
