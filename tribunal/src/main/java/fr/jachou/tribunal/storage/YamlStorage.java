package fr.jachou.tribunal.storage;

import fr.jachou.tribunal.api.models.JudgeMandate;
import fr.jachou.tribunal.api.models.JuryChoice;
import fr.jachou.tribunal.api.models.JuryVote;
import fr.jachou.tribunal.api.models.PrisonTerm;
import fr.jachou.tribunal.api.models.Sentence;
import fr.jachou.tribunal.api.models.SentenceType;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TrialDossier;
import fr.jachou.tribunal.api.models.TrialStatus;
import fr.jachou.tribunal.api.models.TribunalRoom;
import fr.jachou.tribunal.api.models.Verdict;
import fr.jachou.tribunal.api.models.VerdictType;
import fr.jachou.tribunal.utils.LocationUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class YamlStorage implements StorageProvider {
    private final JavaPlugin plugin;
    private final File file;

    public YamlStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "tribunal.yml");
    }

    @Override
    public List<Trial> loadTrials() {
        YamlConfiguration yaml = loadYaml();
        List<Trial> trials = new ArrayList<>();
        ConfigurationSection root = yaml.getConfigurationSection("trials");
        if (root == null) {
            return trials;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            try {
                trials.add(readTrial(id, section));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Unable to load trial " + id + ": " + exception.getMessage());
            }
        }
        return trials;
    }

    @Override
    public List<TribunalRoom> loadRooms() {
        YamlConfiguration yaml = loadYaml();
        List<TribunalRoom> rooms = new ArrayList<>();
        ConfigurationSection root = yaml.getConfigurationSection("rooms");
        if (root == null) {
            return rooms;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section != null) {
                rooms.add(new TribunalRoom(
                    id,
                    section.getString("name", id),
                    LocationUtil.deserialize(section.getString("center")),
                    LocationUtil.deserialize(section.getString("judge_podium")),
                    LocationUtil.deserialize(section.getString("accused_podium")),
                    LocationUtil.deserialize(section.getString("jury_bench"))
                ));
            }
        }
        return rooms;
    }

    @Override
    public Map<UUID, JudgeMandate> loadJudges() {
        YamlConfiguration yaml = loadYaml();
        Map<UUID, JudgeMandate> judges = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("judges");
        if (root == null) {
            return judges;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section != null) {
                UUID uuid = UUID.fromString(key);
                judges.put(uuid, new JudgeMandate(uuid, section.getString("name", key), section.getLong("elected_at"), section.getLong("expires_at")));
            }
        }
        return judges;
    }

    @Override
    public Map<UUID, PrisonTerm> loadPrisonTerms() {
        YamlConfiguration yaml = loadYaml();
        Map<UUID, PrisonTerm> terms = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("prison");
        if (root == null) {
            return terms;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section != null) {
                UUID uuid = UUID.fromString(key);
                PrisonTerm term = new PrisonTerm(uuid, section.getString("trial_id"), section.getLong("started_at"), section.getLong("expires_at"));
                term.setPardoned(section.getBoolean("pardoned", false));
                terms.put(uuid, term);
            }
        }
        return terms;
    }

    @Override
    public int loadNextTrialNumber() {
        return loadYaml().getInt("next_trial_number", 1);
    }

    @Override
    public void save(List<Trial> trials, List<TribunalRoom> rooms, Map<UUID, JudgeMandate> judges, Map<UUID, PrisonTerm> prisonTerms, int nextTrialNumber) throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("next_trial_number", nextTrialNumber);
        ConfigurationSection trialRoot = yaml.createSection("trials");
        for (Trial trial : trials) {
            writeTrial(trialRoot.createSection(trial.getId()), trial);
        }
        ConfigurationSection roomRoot = yaml.createSection("rooms");
        for (TribunalRoom room : rooms) {
            ConfigurationSection section = roomRoot.createSection(room.getId());
            section.set("name", room.getName());
            section.set("center", LocationUtil.serialize(room.getRawCenter()));
            section.set("judge_podium", LocationUtil.serialize(room.getJudgePodium()));
            section.set("accused_podium", LocationUtil.serialize(room.getAccusedPodium()));
            section.set("jury_bench", LocationUtil.serialize(room.getJuryBench()));
        }
        ConfigurationSection judgeRoot = yaml.createSection("judges");
        for (JudgeMandate mandate : judges.values()) {
            ConfigurationSection section = judgeRoot.createSection(mandate.getJudge().toString());
            section.set("name", mandate.getJudgeName());
            section.set("elected_at", mandate.getElectedAt());
            section.set("expires_at", mandate.getExpiresAt());
        }
        ConfigurationSection prisonRoot = yaml.createSection("prison");
        for (PrisonTerm term : prisonTerms.values()) {
            ConfigurationSection section = prisonRoot.createSection(term.getPlayer().toString());
            section.set("trial_id", term.getTrialId());
            section.set("started_at", term.getStartedAt());
            section.set("expires_at", term.getExpiresAt());
            section.set("pardoned", term.isPardoned());
        }
        yaml.save(file);
    }

    private Trial readTrial(String id, ConfigurationSection section) {
        TrialDossier dossier = readDossier(id, section.getConfigurationSection("dossier"));
        Trial trial = new Trial(id, dossier, TrialStatus.valueOf(section.getString("status", "CONVOCATION")), section.getLong("updated_at"));
        if (section.isString("judge.uuid")) {
            trial.setJudge(UUID.fromString(section.getString("judge.uuid")), section.getString("judge.name"));
        }
        trial.setJury(section.getStringList("jury").stream().map(UUID::fromString).toList());
        trial.setStartedAt(section.getLong("started_at"));
        trial.setPhase(section.getString("phase", "CONVOCATION"));
        trial.setAppealed(section.getBoolean("appealed", false));
        ConfigurationSection votes = section.getConfigurationSection("votes");
        if (votes != null) {
            for (String juror : votes.getKeys(false)) {
                ConfigurationSection vote = votes.getConfigurationSection(juror);
                if (vote != null) {
                    trial.putVote(new JuryVote(UUID.fromString(juror), vote.getString("name", juror), JuryChoice.valueOf(vote.getString("choice")), vote.getLong("voted_at")));
                }
            }
        }
        ConfigurationSection verdict = section.getConfigurationSection("verdict");
        if (verdict != null && verdict.isString("type")) {
            trial.setVerdict(new Verdict(VerdictType.valueOf(verdict.getString("type")), uuidOrNull(verdict.getString("judge.uuid")), verdict.getString("judge.name"), verdict.getBoolean("overridden"), verdict.getLong("rendered_at")));
        }
        ConfigurationSection sentence = section.getConfigurationSection("sentence");
        if (sentence != null && sentence.isString("type")) {
            Sentence loaded = new Sentence(SentenceType.valueOf(sentence.getString("type")), sentence.getString("value", ""), uuidOrNull(sentence.getString("judge.uuid")), sentence.getString("judge.name"), sentence.getLong("applied_at"), sentence.getLong("expires_at"));
            loaded.setPardoned(sentence.getBoolean("pardoned", false));
            trial.setSentence(loaded);
        }
        return trial;
    }

    private TrialDossier readDossier(String id, ConfigurationSection section) {
        if (section == null) {
            throw new IllegalStateException("missing dossier");
        }
        return new TrialDossier(
            id,
            UUID.fromString(section.getString("plaintiff.uuid")),
            section.getString("plaintiff.name", "Unknown"),
            UUID.fromString(section.getString("accused.uuid")),
            section.getString("accused.name", "Unknown"),
            section.getStringList("witness_reports"),
            section.getStringList("arrest_tokens"),
            section.getStringList("bravery_reports"),
            section.getLong("filed_at"),
            section.getLong("convocation_deadline")
        );
    }

    private void writeTrial(ConfigurationSection section, Trial trial) {
        section.set("status", trial.getStatus().name());
        section.set("updated_at", trial.getUpdatedAt());
        section.set("started_at", trial.getStartedAt());
        section.set("phase", trial.getPhase());
        section.set("appealed", trial.isAppealed());
        if (trial.getJudge() != null) {
            section.set("judge.uuid", trial.getJudge().toString());
            section.set("judge.name", trial.getJudgeName());
        }
        section.set("jury", trial.getJury().stream().map(UUID::toString).toList());
        writeDossier(section.createSection("dossier"), trial.getDossier());
        ConfigurationSection votes = section.createSection("votes");
        for (JuryVote vote : trial.getVotes().values()) {
            ConfigurationSection current = votes.createSection(vote.getJuror().toString());
            current.set("name", vote.getJurorName());
            current.set("choice", vote.getChoice().name());
            current.set("voted_at", vote.getVotedAt());
        }
        trial.getVerdict().ifPresent(verdict -> {
            section.set("verdict.type", verdict.getType().name());
            if (verdict.getJudge() != null) {
                section.set("verdict.judge.uuid", verdict.getJudge().toString());
            }
            section.set("verdict.judge.name", verdict.getJudgeName());
            section.set("verdict.overridden", verdict.isOverridden());
            section.set("verdict.rendered_at", verdict.getRenderedAt());
        });
        trial.getSentence().ifPresent(sentence -> {
            section.set("sentence.type", sentence.getType().name());
            section.set("sentence.value", sentence.getValue());
            if (sentence.getJudge() != null) {
                section.set("sentence.judge.uuid", sentence.getJudge().toString());
            }
            section.set("sentence.judge.name", sentence.getJudgeName());
            section.set("sentence.applied_at", sentence.getAppliedAt());
            section.set("sentence.expires_at", sentence.getExpiresAt());
            section.set("sentence.pardoned", sentence.isPardoned());
        });
    }

    private void writeDossier(ConfigurationSection section, TrialDossier dossier) {
        section.set("plaintiff.uuid", dossier.getPlaintiff().toString());
        section.set("plaintiff.name", dossier.getPlaintiffName());
        section.set("accused.uuid", dossier.getAccused().toString());
        section.set("accused.name", dossier.getAccusedName());
        section.set("witness_reports", dossier.getWitnessReports());
        section.set("arrest_tokens", dossier.getArrestTokens());
        section.set("bravery_reports", dossier.getBraveryReports());
        section.set("filed_at", dossier.getFiledAt());
        section.set("convocation_deadline", dossier.getConvocationDeadline());
    }

    private YamlConfiguration loadYaml() {
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    private UUID uuidOrNull(String value) {
        return value == null ? null : UUID.fromString(value);
    }
}
