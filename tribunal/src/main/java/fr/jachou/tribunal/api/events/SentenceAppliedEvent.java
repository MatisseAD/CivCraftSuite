package fr.jachou.tribunal.api.events;

import fr.jachou.tribunal.api.models.Sentence;
import fr.jachou.tribunal.api.models.Trial;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SentenceAppliedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Trial trial;
    private final Sentence sentence;
    private final UUID judge;
    private final UUID target;
    private boolean cancelled;

    public SentenceAppliedEvent(Trial trial, Sentence sentence, UUID judge, UUID target) {
        this.trial = trial;
        this.sentence = sentence;
        this.judge = judge;
        this.target = target;
    }

    public Trial getTrial() {
        return trial;
    }

    public Sentence getSentence() {
        return sentence;
    }

    public UUID getJudge() {
        return judge;
    }

    public UUID getTarget() {
        return target;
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
