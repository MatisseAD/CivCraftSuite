package fr.jachou.tribunal.api.events;

import fr.jachou.tribunal.api.models.Trial;
import java.util.List;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TrialStartedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Trial trial;
    private final UUID judge;
    private final UUID accused;
    private final UUID plaintiff;
    private final List<UUID> juryList;
    private boolean cancelled;

    public TrialStartedEvent(Trial trial, UUID judge, UUID accused, UUID plaintiff, List<UUID> juryList) {
        this.trial = trial;
        this.judge = judge;
        this.accused = accused;
        this.plaintiff = plaintiff;
        this.juryList = List.copyOf(juryList);
    }

    public Trial getTrial() {
        return trial;
    }

    public UUID getJudge() {
        return judge;
    }

    public UUID getAccused() {
        return accused;
    }

    public UUID getPlaintiff() {
        return plaintiff;
    }

    public List<UUID> getJuryList() {
        return juryList;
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
