package fr.jachou.tribunal.managers;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.events.AppealFiledEvent;
import fr.jachou.tribunal.api.events.PardonGrantedEvent;
import fr.jachou.tribunal.api.events.TrialStartedEvent;
import fr.jachou.tribunal.api.events.VerdictRenderedEvent;
import fr.jachou.tribunal.api.models.JuryChoice;
import fr.jachou.tribunal.api.models.Sentence;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TrialDossier;
import fr.jachou.tribunal.api.models.TrialStatus;
import fr.jachou.tribunal.api.models.Verdict;
import fr.jachou.tribunal.api.models.VerdictType;
import fr.jachou.tribunal.storage.StorageProvider;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public class TrialManager {
    private final TribunalPlugin plugin;
    private final StorageProvider storage;
    private final Map<String, Trial> trials = new ConcurrentHashMap<>();
    private int nextTrialNumber = 1;

    public TrialManager(TribunalPlugin plugin, StorageProvider storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void load() {
        trials.clear();
        for (Trial trial : storage.loadTrials()) {
            trials.put(trial.getId(), trial);
        }
        nextTrialNumber = Math.max(1, storage.loadNextTrialNumber());
    }

    public void save() {
        try {
            storage.save(
                new ArrayList<>(trials.values()),
                plugin.getRoomManager().getRooms(),
                plugin.getElectionManager().getJudges(),
                plugin.getPrisonManager().getTerms(),
                nextTrialNumber
            );
        } catch (IOException exception) {
            plugin.getLogger().severe("Unable to save tribunal.yml: " + exception.getMessage());
        }
    }

    public Trial openDossier(UUID plaintiff, String plaintiffName, UUID accused, String accusedName, List<String> evidenceReportIds) {
        String id = nextTrialId();
        long now = System.currentTimeMillis();
        long deadline = now + Math.max(1, plugin.getConfig().getLong("tribunal.convocation_delay_hours", 48)) * 60L * 60L * 1000L;
        TrialDossier dossier = new TrialDossier(
            id,
            plaintiff,
            nameOf(plaintiff, plaintiffName),
            accused,
            nameOf(accused, accusedName),
            evidenceReportIds,
            List.of(),
            List.of(),
            now,
            deadline
        );
        Trial trial = new Trial(id, dossier, TrialStatus.CONVOCATION, now);
        trials.put(id, trial);
        save();
        return trial;
    }

    public Optional<Trial> getTrial(String id) {
        return Optional.ofNullable(trials.get(normalize(id)));
    }

    public Optional<Trial> getActiveTrial(UUID player) {
        return trials.values().stream()
            .filter(trial -> trial.getStatus() == TrialStatus.IN_PROGRESS || trial.getStatus() == TrialStatus.DELIBERATION || trial.getStatus() == TrialStatus.CONVOCATION)
            .filter(trial -> trial.involves(player))
            .findFirst();
    }

    public List<Trial> getTrialHistory(UUID player, int limit) {
        return trials.values().stream()
            .filter(trial -> trial.involves(player))
            .sorted(Comparator.comparingLong(Trial::getUpdatedAt).reversed())
            .limit(Math.max(0, limit))
            .toList();
    }

    public List<Trial> getAllTrials() {
        return List.copyOf(trials.values());
    }

    public boolean startTrial(Player judge, Trial trial) {
        if (trial.getStatus() != TrialStatus.CONVOCATION && trial.getStatus() != TrialStatus.DOSSIER_OPEN) {
            return false;
        }
        trial.setJudge(judge.getUniqueId(), judge.getName());
        List<UUID> jury = plugin.getJuryManager().selectJury(trial);
        trial.setJury(jury);
        trial.setStatus(TrialStatus.IN_PROGRESS);
        trial.setStartedAt(System.currentTimeMillis());
        trial.setPhase("CHARGES");
        TrialStartedEvent event = new TrialStartedEvent(trial, judge.getUniqueId(), trial.getDossier().getAccused(), trial.getDossier().getPlaintiff(), jury);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            trial.setStatus(TrialStatus.CONVOCATION);
            save();
            return false;
        }
        for (UUID jurorId : jury) {
            Player juror = Bukkit.getPlayer(jurorId);
            if (juror != null) {
                plugin.getMessages().send(juror, "jury.selected", Map.of("id", trial.getId()));
            }
        }
        if (plugin.getConfig().getBoolean("tribunal.teleport_jury", false)) {
            plugin.getRoomManager().firstRoom().flatMap(room -> Optional.ofNullable(room.getJuryBench())).ifPresent(location -> {
                for (UUID jurorId : jury) {
                    Player juror = Bukkit.getPlayer(jurorId);
                    if (juror != null) {
                        juror.teleport(location);
                    }
                }
            });
        }
        save();
        return true;
    }

    public Optional<Verdict> renderVerdict(Player judge, Trial trial, VerdictType requested, boolean override) {
        VerdictType automatic = computeAutomaticVerdict(trial);
        boolean overridden = requested != automatic;
        if (overridden && !override) {
            return Optional.empty();
        }
        Verdict verdict = new Verdict(requested, judge.getUniqueId(), judge.getName(), overridden, System.currentTimeMillis());
        VerdictRenderedEvent event = new VerdictRenderedEvent(trial, verdict, judge.getUniqueId(), trial.getVotes(), overridden);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return Optional.empty();
        }
        trial.setVerdict(verdict);
        trial.setStatus(TrialStatus.VERDICT_RENDERED);
        trial.setPhase("VERDICT");
        plugin.getIntegrationManager().afterVerdict(trial);
        save();
        return Optional.of(verdict);
    }

    public VerdictType computeAutomaticVerdict(Trial trial) {
        JuryChoice choice = plugin.getJuryManager().automaticChoice(trial);
        if (choice == null) {
            return VerdictType.HUNG;
        }
        return choice == JuryChoice.GUILTY ? VerdictType.GUILTY : VerdictType.INNOCENT;
    }

    public boolean pardon(Player judge, UUID target) {
        Optional<Trial> optional = trials.values().stream()
            .filter(trial -> trial.getDossier().getAccused().equals(target))
            .filter(trial -> trial.getSentence().isPresent())
            .filter(trial -> !trial.getSentence().get().isPardoned())
            .max(Comparator.comparingLong(Trial::getUpdatedAt));
        if (optional.isEmpty()) {
            return false;
        }
        Trial trial = optional.get();
        Sentence sentence = trial.getSentence().get();
        sentence.setPardoned(true);
        trial.setStatus(TrialStatus.PARDONED);
        plugin.getPrisonManager().pardon(target);
        Bukkit.getPluginManager().callEvent(new PardonGrantedEvent(trial, judge.getUniqueId(), target, sentence));
        plugin.getIntegrationManager().afterPardon(trial);
        save();
        return true;
    }

    public boolean fileAppeal(Player appellant, Trial trial) {
        if (trial.isAppealed() || trial.getVerdict().isEmpty() || !trial.getDossier().getAccused().equals(appellant.getUniqueId())) {
            return false;
        }
        long deadline = trial.getVerdict().get().getRenderedAt() + 24L * 60L * 60L * 1000L;
        if (deadline < System.currentTimeMillis()) {
            return false;
        }
        AppealFiledEvent event = new AppealFiledEvent(trial, appellant.getUniqueId(), deadline);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        trial.setAppealed(true);
        trial.setStatus(TrialStatus.APPEALED);
        save();
        return true;
    }

    public void tickConvocations() {
        if (!plugin.getConfig().getBoolean("tribunal.allow_contumace", true)) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Trial trial : trials.values()) {
            if (trial.getStatus() == TrialStatus.CONVOCATION && trial.getDossier().getConvocationDeadline() <= now) {
                Verdict verdict = new Verdict(VerdictType.CONTUMACE, null, "System", false, now);
                trial.setVerdict(verdict);
                trial.setStatus(TrialStatus.VERDICT_RENDERED);
                trial.setPhase("CONTUMACE");
                plugin.getIntegrationManager().afterVerdict(trial);
            }
        }
        save();
    }

    private String nextTrialId() {
        return String.format("T%04d", nextTrialNumber++);
    }

    private String normalize(String id) {
        return id == null ? "" : id.toUpperCase();
    }

    private String nameOf(UUID player, String provided) {
        if (provided != null && !provided.isBlank()) {
            return provided;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player);
        return offlinePlayer.getName() == null ? player.toString() : offlinePlayer.getName();
    }
}
