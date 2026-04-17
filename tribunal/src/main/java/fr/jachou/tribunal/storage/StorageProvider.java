package fr.jachou.tribunal.storage;

import fr.jachou.tribunal.api.models.JudgeMandate;
import fr.jachou.tribunal.api.models.PrisonTerm;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TribunalRoom;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface StorageProvider {
    List<Trial> loadTrials();

    List<TribunalRoom> loadRooms();

    Map<UUID, JudgeMandate> loadJudges();

    Map<UUID, PrisonTerm> loadPrisonTerms();

    int loadNextTrialNumber();

    void save(List<Trial> trials, List<TribunalRoom> rooms, Map<UUID, JudgeMandate> judges, Map<UUID, PrisonTerm> prisonTerms, int nextTrialNumber) throws IOException;
}
