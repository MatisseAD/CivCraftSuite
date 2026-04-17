package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;

public class DecayManager {
    private static final long DAY_MILLIS = 24L * 60L * 60L * 1000L;

    private final ReputationPlugin plugin;

    public DecayManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        long minutes = Math.max(1, plugin.getConfig().getLong("reputation.natural_decay.check_interval_minutes", 60));
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::runDecay, 20L * 60L, minutes * 60L * 20L);
    }

    public void runDecay() {
        if (!plugin.getConfig().getBoolean("reputation.natural_decay.enabled", false)) {
            return;
        }
        long now = System.currentTimeMillis();
        int positiveThreshold = plugin.getConfig().getInt("reputation.natural_decay.positive_decay_threshold", 80);
        double negativeRecovery = plugin.getConfig().getDouble("reputation.natural_decay.negative_recovery_per_day", 1.0);
        double positiveDecay = plugin.getConfig().getDouble("reputation.natural_decay.positive_decay_per_day", 0.5);
        for (PlayerReputation reputation : plugin.getReputationManager().getAll().values()) {
            long days = (now - reputation.getLastDecayAt()) / DAY_MILLIS;
            if (days <= 0) {
                continue;
            }
            int delta = 0;
            if (reputation.getScore() < 0) {
                delta = (int) Math.max(1, Math.round(days * negativeRecovery));
            } else if (reputation.getScore() > positiveThreshold) {
                delta = -(int) Math.max(1, Math.round(days * positiveDecay));
            }
            reputation.setLastDecayAt(now);
            if (delta != 0) {
                plugin.getReputationManager().addPoints(reputation.getPlayer(), reputation.getPlayerName(), delta, "Decroissance naturelle", "Decay");
            }
        }
        plugin.getReputationManager().save();
    }
}
