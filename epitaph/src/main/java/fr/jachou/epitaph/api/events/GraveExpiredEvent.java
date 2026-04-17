package fr.jachou.epitaph.api.events;

import fr.jachou.epitaph.api.models.Grave;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GraveExpiredEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Grave grave;

    public GraveExpiredEvent(Grave grave) {
        this.grave = grave;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Grave getGrave() {
        return grave;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
