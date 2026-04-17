package fr.jachou.tribunal.api.events;

import fr.jachou.tribunal.api.models.Sentence;
import fr.jachou.tribunal.api.models.Trial;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PardonGrantedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Trial trial;
    private final UUID judge;
    private final UUID pardoned;
    private final Sentence originalSentence;

    public PardonGrantedEvent(Trial trial, UUID judge, UUID pardoned, Sentence originalSentence) {
        this.trial = trial;
        this.judge = judge;
        this.pardoned = pardoned;
        this.originalSentence = originalSentence;
    }

    public Trial getTrial() {
        return trial;
    }

    public UUID getJudge() {
        return judge;
    }

    public UUID getPardoned() {
        return pardoned;
    }

    public Sentence getOriginalSentence() {
        return originalSentence;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
