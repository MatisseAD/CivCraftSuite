package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeSeverity;
import fr.jachou.witness.api.models.CrimeType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {
    private final WitnessPlugin plugin;

    public PlayerDeathListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        CrimeSeverity severity = plugin.getCrimeManager().severityOf(CrimeType.PLAYER_MURDER);
        if (plugin.getIntegrationManager().isReanimateEnabled()
            && plugin.getConfig().getBoolean("integration.reanimatemc.execution_aggravation", true)
            && plugin.getIntegrationManager().getReanimateMC().isKnockedOut(victim)) {
            severity = severity.aggravate();
        }
        plugin.getCrimeManager().detectCrime(killer, victim.getUniqueId(), victim.getName(), CrimeType.PLAYER_MURDER, victim.getLocation(), severity);
    }
}
