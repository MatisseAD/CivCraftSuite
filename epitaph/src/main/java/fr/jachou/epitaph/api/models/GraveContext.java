package fr.jachou.epitaph.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GraveContext {
    private String deathCause = "Inconnue";
    private String lastWords = "";
    private boolean judicialExecution;
    private boolean permanent;
    private final List<String> contextLines = new ArrayList<>();

    public String getDeathCause() {
        return deathCause;
    }

    public void setDeathCause(String deathCause) {
        if (deathCause != null && !deathCause.isBlank()) {
            this.deathCause = deathCause;
        }
    }

    public String getLastWords() {
        return lastWords;
    }

    public void setLastWords(String lastWords) {
        this.lastWords = lastWords == null ? "" : lastWords;
    }

    public boolean isJudicialExecution() {
        return judicialExecution;
    }

    public void setJudicialExecution(boolean judicialExecution) {
        this.judicialExecution = judicialExecution;
        if (judicialExecution) {
            this.permanent = true;
        }
    }

    public boolean isPermanent() {
        return permanent;
    }

    public void setPermanent(boolean permanent) {
        this.permanent = permanent;
    }

    public void addContextLine(String line) {
        if (line != null && !line.isBlank() && contextLines.size() < 12) {
            contextLines.add(line);
        }
    }

    public List<String> getContextLines() {
        return Collections.unmodifiableList(contextLines);
    }
}
