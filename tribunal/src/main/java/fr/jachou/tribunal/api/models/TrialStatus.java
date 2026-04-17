package fr.jachou.tribunal.api.models;

public enum TrialStatus {
    DOSSIER_OPEN,
    CONVOCATION,
    IN_PROGRESS,
    DELIBERATION,
    VERDICT_RENDERED,
    SENTENCED,
    PARDONED,
    APPEALED,
    ARCHIVED
}
