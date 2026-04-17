package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.ReputationTier;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class EffectManager {
    private final ReputationPlugin plugin;

    public EffectManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public void playTierChange(java.util.UUID playerId, ReputationTier tier) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !plugin.getEffectsConfig().getBoolean("effects.enabled", true)) {
            return;
        }
        if (plugin.getEffectsConfig().getBoolean("effects.tier_change.sound_enabled", true)) {
            playSound(player, effectValue(tier, "sound", tier.getSound()), 0.8f);
        }
        if (plugin.getEffectsConfig().getBoolean("effects.tier_change.particles_enabled", true)) {
            spawnParticle(player, effectValue(tier, "particle", tier.getParticle()), 16);
        }
    }

    public void playZoneDenied(Player player) {
        if (!plugin.getEffectsConfig().getBoolean("effects.enabled", true)) {
            return;
        }
        playSound(player, plugin.getEffectsConfig().getString("effects.zones.deny_sound", "BLOCK_ANVIL_LAND"), 0.7f);
        if (plugin.getEffectsConfig().getBoolean("effects.zones.deny_particles", true)) {
            spawnParticle(player, "SMOKE_NORMAL", 10);
        }
    }

    private String effectValue(ReputationTier tier, String key, String fallback) {
        return plugin.getEffectsConfig().getString("effects.tiers." + tier.getId() + "." + key, fallback);
    }

    private void playSound(Player player, String soundName, float volume) {
        if (soundName == null || soundName.isBlank()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase(Locale.ROOT));
            player.playSound(player.getLocation(), sound, volume, 1.0f);
        } catch (IllegalArgumentException ignored) {
            plugin.getLogger().fine("Unknown sound in effects.yml: " + soundName);
        }
    }

    private void spawnParticle(Player player, String particleName, int count) {
        if (particleName == null || particleName.isBlank()) {
            return;
        }
        try {
            Particle particle = Particle.valueOf(particleName.toUpperCase(Locale.ROOT));
            player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1.0, 0), count, 0.35, 0.55, 0.35, 0.01);
        } catch (IllegalArgumentException ignored) {
            plugin.getLogger().fine("Unknown particle in effects.yml: " + particleName);
        }
    }
}
