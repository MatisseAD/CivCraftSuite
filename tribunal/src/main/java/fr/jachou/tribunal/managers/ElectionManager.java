package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.JudgeMandate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ElectionManager {
    private final TribunalPlugin plugin;
    private final Map<UUID, JudgeMandate> judges = new ConcurrentHashMap<>();
    private final Map<UUID, String> candidates = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> votes = new ConcurrentHashMap<>();
    private long electionEndsAt;

    public ElectionManager(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(Map<UUID, JudgeMandate> loadedJudges) {
        judges.clear();
        judges.putAll(loadedJudges);
    }

    public void startElection(long hours) {
        candidates.clear();
        votes.clear();
        electionEndsAt = System.currentTimeMillis() + hours * 60L * 60L * 1000L;
    }

    public boolean isElectionOpen() {
        return electionEndsAt > System.currentTimeMillis();
    }

    public void addCandidate(Player player) {
        candidates.put(player.getUniqueId(), player.getName());
    }

    public boolean vote(Player voter, UUID candidate) {
        if (!candidates.containsKey(candidate)) {
            return false;
        }
        votes.put(voter.getUniqueId(), candidate);
        return true;
    }

    public void closeElection(int judgeCount) {
        Map<UUID, Long> counts = new HashMap<>();
        for (UUID candidate : votes.values()) {
            counts.merge(candidate, 1L, Long::sum);
        }
        long now = System.currentTimeMillis();
        long expires = now + Math.max(1, plugin.getConfig().getLong("tribunal.judge_mandate_days", 14)) * 24L * 60L * 60L * 1000L;
        counts.entrySet().stream()
            .sorted(Map.Entry.<UUID, Long>comparingByValue(Comparator.reverseOrder()))
            .limit(Math.max(1, judgeCount))
            .forEach(entry -> judges.put(entry.getKey(), new JudgeMandate(entry.getKey(), candidates.getOrDefault(entry.getKey(), entry.getKey().toString()), now, expires)));
        candidates.clear();
        votes.clear();
        electionEndsAt = 0L;
        plugin.getTrialManager().save();
    }

    public boolean dismiss(UUID judge) {
        boolean removed = judges.remove(judge) != null;
        if (removed) {
            plugin.getTrialManager().save();
        }
        return removed;
    }

    public boolean isJudge(UUID player) {
        JudgeMandate mandate = judges.get(player);
        return mandate != null && mandate.getExpiresAt() > System.currentTimeMillis();
    }

    public Optional<UUID> findCandidateByName(String name) {
        return candidates.entrySet().stream()
            .filter(entry -> entry.getValue().equalsIgnoreCase(name))
            .map(Map.Entry::getKey)
            .findFirst();
    }

    public Map<UUID, JudgeMandate> getJudges() {
        return new LinkedHashMap<>(judges);
    }

    public String judgeNames() {
        return String.join(", ", judges.values().stream().map(JudgeMandate::getJudgeName).toList());
    }
}
