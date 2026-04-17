package fr.jachou.epitaph.api.events;

import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.api.models.GraveState;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GraveDegradedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Grave grave;
    private final GraveState previousState;
    private final GraveState newState;

    public GraveDegradedEvent(Grave grave, GraveState previousState, GraveState newState) {
        this.grave = grave;
        this.previousState = previousState;
        this.newState = newState;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Grave getGrave() {
        return grave;
    }

    public GraveState getPreviousState() {
        return previousState;
    }

    public GraveState getNewState() {
        return newState;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
