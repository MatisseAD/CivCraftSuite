package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationTier;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class NametagManager {
    private final ReputationPlugin plugin;

    public NametagManager(ReputationPlugin plugin) {
        this.plugin = plugin;
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player.getUniqueId());
        }
    }

    public void update(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return;
        }
        if (!plugin.getConfig().getBoolean("reputation.nametag_enabled", true)) {
            removeFromRepTeams(player);
            return;
        }
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(playerId, player.getName());
        ReputationTier tier = plugin.getTierManager().getTier(reputation.getScore());
        if (plugin.getConfig().getBoolean("reputation.hide_neutral_tag", true) && tier.isHideIfNeutral()) {
            removeFromRepTeams(player);
            return;
        }
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        removeFromRepTeams(player);
        Team team = scoreboard.getTeam(teamName(tier));
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName(tier));
            team.setPrefix(ChatColor.translateAlternateColorCodes('&', tier.getPrefix()) + ChatColor.RESET + " ");
            team.setColor(tier.getNametagColor());
        }
        team.addEntry(player.getName());
    }

    private void removeFromRepTeams(OfflinePlayer player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Set<Team> teams = new HashSet<>(scoreboard.getTeams());
        for (Team team : teams) {
            if (team.getName().startsWith("rep_")) {
                team.removeEntry(player.getName());
            }
        }
    }

    private String teamName(ReputationTier tier) {
        String normalized = tier.getId().replaceAll("[^A-Za-z0-9_]", "_");
        return ("rep_" + normalized).length() > 16 ? ("rep_" + normalized).substring(0, 16) : "rep_" + normalized;
    }
}
