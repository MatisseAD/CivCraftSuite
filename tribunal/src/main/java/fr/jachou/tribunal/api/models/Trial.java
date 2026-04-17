package fr.jachou.tribunal.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class Trial {
    private final String id;
    private final TrialDossier dossier;
    private TrialStatus status;
    private UUID judge;
    private String judgeName;
    private final List<UUID> jury = new ArrayList<>();
    private final Map<UUID, JuryVote> votes = new LinkedHashMap<>();
    private Verdict verdict;
    private Sentence sentence;
    private String phase = "CONVOCATION";
    private long startedAt;
    private long updatedAt;
    private boolean appealed;

    public Trial(String id, TrialDossier dossier, TrialStatus status, long updatedAt) {
        this.id = id;
        this.dossier = dossier;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public TrialDossier getDossier() {
        return dossier;
    }

    public TrialStatus getStatus() {
        return status;
    }

    public void setStatus(TrialStatus status) {
        this.status = status;
        touch();
    }

    public UUID getJudge() {
        return judge;
    }

    public void setJudge(UUID judge, String judgeName) {
        this.judge = judge;
        this.judgeName = judgeName;
        touch();
    }

    public String getJudgeName() {
        return judgeName;
    }

    public List<UUID> getJury() {
        return Collections.unmodifiableList(jury);
    }

    public void setJury(List<UUID> jurors) {
        jury.clear();
        jury.addAll(jurors);
        touch();
    }

    public Map<UUID, JuryVote> getVotes() {
        return Collections.unmodifiableMap(votes);
    }

    public void putVote(JuryVote vote) {
        votes.put(vote.getJuror(), vote);
        touch();
    }

    public Optional<Verdict> getVerdict() {
        return Optional.ofNullable(verdict);
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
        touch();
    }

    public Optional<Sentence> getSentence() {
        return Optional.ofNullable(sentence);
    }

    public void setSentence(Sentence sentence) {
        this.sentence = sentence;
        touch();
    }

    public String getPhase() {
        return phase;
    }

    public void setPhase(String phase) {
        this.phase = phase;
        touch();
    }

    public long getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(long startedAt) {
        this.startedAt = startedAt;
        touch();
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public boolean isAppealed() {
        return appealed;
    }

    public void setAppealed(boolean appealed) {
        this.appealed = appealed;
        touch();
    }

    public boolean involves(UUID player) {
        return dossier.getAccused().equals(player)
            || dossier.getPlaintiff().equals(player)
            || player.equals(judge)
            || jury.contains(player);
    }

    private void touch() {
        updatedAt = System.currentTimeMillis();
    }
}
