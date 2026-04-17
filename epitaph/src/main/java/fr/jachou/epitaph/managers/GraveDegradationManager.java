package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.events.GraveDegradedEvent;
import fr.jachou.epitaph.api.events.GraveExpiredEvent;
import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveState;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.time.Instant;

public class GraveDegradationManager {
    private final JavaPlugin plugin;
    private final GraveManager graveManager;
    private BukkitTask task;

    public GraveDegradationManager(JavaPlugin plugin, GraveManager graveManager) {
        this.plugin = plugin;
        this.graveManager = graveManager;
    }

    public void start() {
        stop();
        long minutes = Math.max(1L, plugin.getConfig().getLong("degradation.check_interval_minutes", 10L));
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L * 30L, minutes * 60L * 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void tick() {
        boolean changed = false;
        for (Grave grave : graveManager.getAllHistory()) {
            if (!grave.isActive()) {
                continue;
            }
            if (grave.getChestExpiresAt() != null && !grave.isChestExpired() && Instant.now().isAfter(grave.getChestExpiresAt())) {
                Bukkit.getPluginManager().callEvent(new GraveExpiredEvent(grave));
                graveManager.expireChest(grave);
                changed = true;
            }
            if (plugin.getConfig().getBoolean("degradation.enabled", true) && !grave.isPermanent()) {
                GraveState nextState = computeState(grave);
                if (nextState != grave.getState()) {
                    GraveState previous = grave.getState();
                    grave.setState(nextState);
                    Bukkit.getPluginManager().callEvent(new GraveDegradedEvent(grave, previous, nextState));
                    graveManager.getGraveBuilder().updateForState(grave);
                    if (nextState == GraveState.GONE) {
                        grave.setArchived(true);
                    }
                    changed = true;
                }
            }
        }
        if (changed) {
            graveManager.save();
        }
    }

    private GraveState computeState(Grave grave) {
        long ageHours = Duration.between(grave.getCreatedAt(), Instant.now()).toHours();
        long freshHours = plugin.getConfig().getLong("degradation.fresh_hours", 24L);
        long ancientHours = plugin.getConfig().getLong("degradation.ancient_hours", 168L);
        long ruinHours = plugin.getConfig().getLong("degradation.ruin_hours", 720L);
        if (plugin.getConfig().getBoolean("degradation.auto_delete", false) && ageHours >= ruinHours) {
            return GraveState.GONE;
        }
        if (ageHours >= ancientHours) {
            return GraveState.RUIN;
        }
        if (ageHours >= freshHours) {
            return GraveState.ANCIENT;
        }
        return GraveState.FRESH;
    }
}
