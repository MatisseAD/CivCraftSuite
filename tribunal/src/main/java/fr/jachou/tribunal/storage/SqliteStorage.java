package fr.jachou.tribunal.storage;

import fr.jachou.tribunal.api.models.JudgeMandate;
import fr.jachou.tribunal.api.models.PrisonTerm;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.TribunalRoom;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SqliteStorage implements StorageProvider {
    @Override
    public List<Trial> loadTrials() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public List<TribunalRoom> loadRooms() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public Map<UUID, JudgeMandate> loadJudges() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public Map<UUID, PrisonTerm> loadPrisonTerms() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public int loadNextTrialNumber() {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }

    @Override
    public void save(List<Trial> trials, List<TribunalRoom> rooms, Map<UUID, JudgeMandate> judges, Map<UUID, PrisonTerm> prisonTerms, int nextTrialNumber) throws IOException {
        throw new UnsupportedOperationException("SQLite storage is reserved for the high-load roadmap.");
    }
}
