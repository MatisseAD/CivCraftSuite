package fr.jachou.witness.managers;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.PublicZone;
import java.util.Comparator;
import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;

public class ZoneManager {
    private final WitnessPlugin plugin;

    public ZoneManager(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    public void addZone(String name, Location location) {
        plugin.getRecordManager().putZone(new PublicZone(name, location));
    }

    public boolean createNotice(CrimeRecord record) {
        if (!plugin.getConfig().getBoolean("witness.public_zone_signs", true)) {
            return false;
        }
        Optional<PublicZone> nearest = nearestZone(record.getRawLocation());
        if (nearest.isEmpty()) {
            return false;
        }
        Block block = nearest.get().getRawLocation().getBlock();
        if (!block.getType().isAir() && !(block.getState() instanceof Sign)) {
            block = block.getRelative(0, 1, 0);
        }
        if (!block.getType().isAir() && !(block.getState() instanceof Sign)) {
            return false;
        }
        block.setType(Material.OAK_SIGN);
        if (block.getState() instanceof Sign sign) {
            sign.setLine(0, ChatColor.DARK_RED + "CRIME #" + record.getReportId());
            sign.setLine(1, ChatColor.WHITE + limit(record.getCrimeType().getDisplayName(), 14));
            sign.setLine(2, ChatColor.GOLD + limit(record.getCriminalName(), 14));
            sign.setLine(3, ChatColor.GRAY + record.getSeverity().name());
            sign.update(true, false);
            return true;
        }
        return false;
    }

    private Optional<PublicZone> nearestZone(Location location) {
        if (location == null || location.getWorld() == null) {
            return Optional.empty();
        }
        return plugin.getRecordManager().getZones().values().stream()
            .filter(zone -> zone.getRawLocation() != null && zone.getRawLocation().getWorld() != null)
            .filter(zone -> zone.getRawLocation().getWorld().equals(location.getWorld()))
            .min(Comparator.comparingDouble(zone -> zone.getRawLocation().distanceSquared(location)));
    }

    private String limit(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
