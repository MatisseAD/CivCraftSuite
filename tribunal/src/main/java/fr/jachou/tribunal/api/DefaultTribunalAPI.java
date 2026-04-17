package fr.jachou.tribunal.api;

import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TrialDossier;
import fr.jachou.tribunal.api.models.Verdict;
import fr.jachou.tribunal.managers.ElectionManager;
import fr.jachou.tribunal.managers.PrisonManager;
import fr.jachou.tribunal.managers.TrialManager;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DefaultTribunalAPI implements TribunalAPI {
    private final TrialManager trialManager;
    private final PrisonManager prisonManager;
    private final ElectionManager electionManager;

    public DefaultTribunalAPI(TrialManager trialManager, PrisonManager prisonManager, ElectionManager electionManager) {
        this.trialManager = trialManager;
        this.prisonManager = prisonManager;
        this.electionManager = electionManager;
    }

    @Override
    public Optional<Trial> getActiveTrial(UUID player) {
        return trialManager.getActiveTrial(player);
    }

    @Override
    public List<Trial> getTrialHistory(UUID player, int limit) {
        return trialManager.getTrialHistory(player, limit);
    }

    @Override
    public TrialDossier openDossier(UUID plaintiff, UUID accused, List<String> evidenceReportIds) {
        return trialManager.openDossier(plaintiff, null, accused, null, evidenceReportIds).getDossier();
    }

    @Override
    public Optional<Verdict> getVerdict(String trialId) {
        return trialManager.getTrial(trialId).flatMap(Trial::getVerdict);
    }

    @Override
    public boolean isImprisoned(UUID player) {
        return prisonManager.isImprisoned(player);
    }

    @Override
    public long getRemainingPrisonTime(UUID player) {
        return prisonManager.getRemainingSeconds(player);
    }

    @Override
    public boolean isJudge(UUID player) {
        return electionManager.isJudge(player);
    }
}
