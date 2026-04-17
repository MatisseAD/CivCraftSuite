package fr.jachou.tribunal.api;

import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TrialDossier;
import fr.jachou.tribunal.api.models.Verdict;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TribunalAPI {
    Optional<Trial> getActiveTrial(UUID player);

    List<Trial> getTrialHistory(UUID player, int limit);

    TrialDossier openDossier(UUID plaintiff, UUID accused, List<String> evidenceReportIds);

    Optional<Verdict> getVerdict(String trialId);

    boolean isImprisoned(UUID player);

    long getRemainingPrisonTime(UUID player);

    boolean isJudge(UUID player);
}
