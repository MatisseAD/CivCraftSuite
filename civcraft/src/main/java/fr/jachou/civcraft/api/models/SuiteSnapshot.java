package fr.jachou.civcraft.api.models;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public class SuiteSnapshot {
    private final List<CivCraftModule> modules;
    private final SuiteHealth health;
    private final Instant createdAt;
    private final List<String> issues;

    public SuiteSnapshot(Collection<CivCraftModule> modules, SuiteHealth health, Instant createdAt, List<String> issues) {
        this.modules = List.copyOf(modules);
        this.health = health;
        this.createdAt = createdAt;
        this.issues = List.copyOf(issues);
    }

    public List<CivCraftModule> getModules() {
        return modules;
    }

    public SuiteHealth getHealth() {
        return health;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<String> getIssues() {
        return issues;
    }
}
