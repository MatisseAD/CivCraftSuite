package fr.jachou.witness.api.models;

public enum CrimeSeverity {
    MINOR(1),
    MODERATE(2),
    GRAVE(3);

    private final int weight;

    CrimeSeverity(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public CrimeSeverity aggravate() {
        return switch (this) {
            case MINOR -> MODERATE;
            case MODERATE, GRAVE -> GRAVE;
        };
    }
}
