package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.Trial;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ChatManager {
    private final TribunalPlugin plugin;

    public ChatManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleTrialChat(Player player, String message) {
        if (!plugin.getConfig().getBoolean("tribunal.restrict_chat_during_trial", true)) {
            return false;
        }
        Optional<Trial> optional = plugin.getTrialManager().getActiveTrial(player.getUniqueId());
        if (optional.isEmpty()) {
            return false;
        }
        Trial trial = optional.get();
        String phase = trial.getPhase();
        if ("ACCUSATION".equalsIgnoreCase(phase) && trial.getDossier().getPlaintiff().equals(player.getUniqueId())) {
            broadcast(trial, plugin.getMessages().get("trial.chat-accusation", Map.of("player", player.getName(), "message", message)));
            return true;
        }
        if ("DEFENSE".equalsIgnoreCase(phase) && trial.getDossier().getAccused().equals(player.getUniqueId())) {
            broadcast(trial, plugin.getMessages().get("trial.chat-defense", Map.of("player", player.getName(), "message", message)));
            return true;
        }
        return false;
    }

    public void broadcast(Trial trial, String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (trial.involves(player.getUniqueId())) {
                player.sendMessage(message);
            }
        }
    }
}
