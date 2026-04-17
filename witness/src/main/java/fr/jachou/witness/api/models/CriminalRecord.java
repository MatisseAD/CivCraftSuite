package fr.jachou.witness.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CriminalRecord {
    private final UUID player;
    private final List<CrimeRecord> crimes = new ArrayList<>();

    public CriminalRecord(UUID player) {
        this.player = player;
    }

    public UUID getPlayer() {
        return player;
    }

    public void addCrime(CrimeRecord crimeRecord) {
        crimes.add(crimeRecord);
    }

    public List<CrimeRecord> getCrimes() {
        return Collections.unmodifiableList(crimes);
    }
}
