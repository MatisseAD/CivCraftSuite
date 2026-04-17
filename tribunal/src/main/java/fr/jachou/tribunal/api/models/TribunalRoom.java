package fr.jachou.tribunal.api.models;

import org.bukkit.Location;

public class TribunalRoom {
    private final String id;
    private final String name;
    private final Location center;
    private final Location judgePodium;
    private final Location accusedPodium;
    private final Location juryBench;

    public TribunalRoom(String id, String name, Location center, Location judgePodium, Location accusedPodium, Location juryBench) {
        this.id = id;
        this.name = name;
        this.center = center == null ? null : center.clone();
        this.judgePodium = judgePodium == null ? null : judgePodium.clone();
        this.accusedPodium = accusedPodium == null ? null : accusedPodium.clone();
        this.juryBench = juryBench == null ? null : juryBench.clone();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getCenter() {
        return center == null ? null : center.clone();
    }

    public Location getRawCenter() {
        return center;
    }

    public Location getJudgePodium() {
        return judgePodium == null ? null : judgePodium.clone();
    }

    public Location getAccusedPodium() {
        return accusedPodium == null ? null : accusedPodium.clone();
    }

    public Location getJuryBench() {
        return juryBench == null ? null : juryBench.clone();
    }
}
