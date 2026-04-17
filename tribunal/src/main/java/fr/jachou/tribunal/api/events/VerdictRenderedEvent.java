package fr.jachou.tribunal.api.events;

import fr.jachou.tribunal.api.models.JuryVote;
import fr.jachou.tribunal.api.models.Trial;
import fr.jachou.tribunal.api.models.Verdict;
import java.util.Map;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VerdictRenderedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Trial trial;
    private final Verdict verdict;
    private final UUID judge;
    private final Map<UUID, JuryVote> juryVotes;
    private final boolean wasOverridden;
    private boolean cancelled;

    public VerdictRenderedEvent(Trial trial, Verdict verdict, UUID judge, Map<UUID, JuryVote> juryVotes, boolean wasOverridden) {
        this.trial = trial;
        this.verdict = verdict;
        this.judge = judge;
        this.juryVotes = Map.copyOf(juryVotes);
        this.wasOverridden = wasOverridden;
    }

    public Trial getTrial() {
        return trial;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public UUID getJudge() {
        return judge;
    }

    public Map<UUID, JuryVote> getJuryVotes() {
        return juryVotes;
    }

    public boolean wasOverridden() {
        return wasOverridden;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
