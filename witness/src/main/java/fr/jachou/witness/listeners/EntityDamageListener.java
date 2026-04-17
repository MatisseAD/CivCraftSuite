package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class EntityDamageListener implements Listener {
    private final WitnessPlugin plugin;
    private final Map<String, Long> cooldowns = new HashMap<>();

    public EntityDamageListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        Player attacker = resolvePlayer(event.getDamager());
        if (attacker == null || attacker.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        if (!plugin.getCrimeManager().isCrimeEnabled(CrimeType.ASSAULT)) {
            return;
        }
        if (victim.getHealth() - event.getFinalDamage() <= 0.0) {
            return;
        }
        if (event.getFinalDamage() < plugin.getCrimeManager().assaultMinDamage()) {
            return;
        }
        String key = attacker.getUniqueId() + ":" + victim.getUniqueId();
        long now = System.currentTimeMillis();
        if (cooldowns.getOrDefault(key, 0L) > now) {
            return;
        }
        cooldowns.put(key, now + plugin.getCrimeManager().assaultCooldownMillis());
        plugin.getCrimeManager().detectCrime(attacker, victim.getUniqueId(), victim.getName(), CrimeType.ASSAULT, victim.getLocation(), null);
    }

    private Player resolvePlayer(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof org.bukkit.entity.Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }
}
