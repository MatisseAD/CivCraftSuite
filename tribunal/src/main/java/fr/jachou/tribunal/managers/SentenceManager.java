package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.events.SentenceAppliedEvent;
import fr.jachou.tribunal.api.models.Sentence;
import fr.jachou.tribunal.api.models.SentenceType;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TrialStatus;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SentenceManager {
    private final TribunalPlugin plugin;

    public SentenceManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean apply(Player judge, Trial trial, SentenceType type, String value) {
        if (!plugin.getConfig().getBoolean("sentences." + type.name().toLowerCase() + ".enabled", false)) {
            return false;
        }
        long now = System.currentTimeMillis();
        long expiresAt = computeExpiration(type, value, now);
        Sentence sentence = new Sentence(type, value == null ? "" : value, judge.getUniqueId(), judge.getName(), now, expiresAt);
        SentenceAppliedEvent event = new SentenceAppliedEvent(trial, sentence, judge.getUniqueId(), trial.getDossier().getAccused());
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        trial.setSentence(sentence);
        trial.setStatus(TrialStatus.SENTENCED);
        applyEffects(trial, sentence);
        plugin.getTrialManager().save();
        return true;
    }

    private void applyEffects(Trial trial, Sentence sentence) {
        Player accused = Bukkit.getPlayer(trial.getDossier().getAccused());
        switch (sentence.getType()) {
            case PRISON -> {
                int minutes = parsePositive(sentence.getValue(), 10);
                int max = plugin.getConfig().getInt("sentences.prison.max_duration_minutes", 1440);
                minutes = Math.min(minutes, max);
                if (accused != null) {
                    plugin.getPrisonManager().imprison(accused, trial.getId(), minutes);
                    plugin.getMessages().send(accused, "sentence.prison", Map.of("minutes", String.valueOf(minutes)));
                }
            }
            case FINE -> {
                if (accused != null) {
                    int stacks = Math.min(parsePositive(sentence.getValue(), 1), plugin.getConfig().getInt("sentences.fine.max_stacks", 10));
                    int removed = removeFineItems(accused, stacks);
                    plugin.getMessages().send(accused, "sentence.fine", Map.of("items", String.valueOf(removed)));
                }
            }
            case REPUTATION_PENALTY -> {
                if (plugin.getIntegrationManager().isReputationEnabled()) {
                    int max = plugin.getConfig().getInt("sentences.reputation_penalty.max_additional_penalty", 40);
                    int penalty = Math.min(parsePositive(sentence.getValue(), 5), max);
                    plugin.getIntegrationManager().getReputation().addPoints(trial.getDossier().getAccused(), -penalty, "Sentence Tribunal");
                }
            }
            case EXECUTION -> {
                if (accused != null) {
                    if (plugin.getIntegrationManager().isReanimateEnabled()) {
                        plugin.getIntegrationManager().getReanimateMC().judicialExecution(accused);
                    } else {
                        accused.setHealth(0.0);
                    }
                }
            }
            case COMMUNITY_SERVICE, ZONE_BAN -> {
                if (accused != null) {
                    plugin.getMessages().send(accused, "sentence.community", Map.of("value", sentence.getValue()));
                }
            }
        }
    }

    private long computeExpiration(SentenceType type, String value, long now) {
        return switch (type) {
            case PRISON -> now + Math.min(parsePositive(value, 10), plugin.getConfig().getInt("sentences.prison.max_duration_minutes", 1440)) * 60L * 1000L;
            case ZONE_BAN -> now + Math.min(parsePositive(value, 1), plugin.getConfig().getInt("sentences.zone_ban.max_duration_hours", 168)) * 60L * 60L * 1000L;
            default -> 0L;
        };
    }

    private int removeFineItems(Player player, int stacks) {
        int maxItems = stacks * 64;
        int removed = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || item.getType() == Material.AIR || removed >= maxItems) {
                continue;
            }
            int take = Math.min(item.getAmount(), maxItems - removed);
            item.setAmount(item.getAmount() - take);
            removed += take;
        }
        player.updateInventory();
        return removed;
    }

    private int parsePositive(String value, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (RuntimeException exception) {
            return fallback;
        }
    }
}
