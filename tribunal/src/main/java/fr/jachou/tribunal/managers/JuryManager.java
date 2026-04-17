package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.JuryChoice;
import fr.jachou.tribunal.api.models.JuryVote;
import fr.jachou.tribunal.api.models.Trial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class JuryManager {
    private final TribunalPlugin plugin;

    public JuryManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public List<UUID> selectJury(Trial trial) {
        List<Player> eligible = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission("tribunal.jury") || player.hasPermission("tribunal.jury.exempt")) {
                continue;
            }
            if (trial.getDossier().getAccused().equals(player.getUniqueId())
                || trial.getDossier().getPlaintiff().equals(player.getUniqueId())
                || player.getUniqueId().equals(trial.getJudge())) {
                continue;
            }
            if (plugin.getIntegrationManager().isReputationEnabled()) {
                int score = plugin.getIntegrationManager().getReputation().getScore(player.getUniqueId());
                if (score < plugin.getConfig().getInt("tribunal.jury_min_reputation", -9)) {
                    continue;
                }
            }
            eligible.add(player);
        }
        Collections.shuffle(eligible);
        int size = Math.min(Math.max(1, plugin.getConfig().getInt("tribunal.jury_size", 5)), eligible.size());
        return eligible.stream().limit(size).map(Player::getUniqueId).toList();
    }

    public boolean vote(Player juror, Trial trial, JuryChoice choice) {
        if (!trial.getJury().contains(juror.getUniqueId())) {
            return false;
        }
        trial.putVote(new JuryVote(juror.getUniqueId(), juror.getName(), choice, System.currentTimeMillis()));
        plugin.getTrialManager().save();
        return true;
    }

    public JuryChoice automaticChoice(Trial trial) {
        long guilty = trial.getVotes().values().stream().filter(vote -> vote.getChoice() == JuryChoice.GUILTY).count();
        long innocent = trial.getVotes().values().stream().filter(vote -> vote.getChoice() == JuryChoice.INNOCENT).count();
        if (guilty == innocent) {
            return null;
        }
        return guilty > innocent ? JuryChoice.GUILTY : JuryChoice.INNOCENT;
    }
}
