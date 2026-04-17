package fr.jachou.bountyboard.api.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class BountyPlacedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID poster;
    private final UUID target;
    private final List<ItemStack> reward;
    private final Location boardLocation;
    private boolean cancelled;

    public BountyPlacedEvent(UUID poster, UUID target, List<ItemStack> reward, Location boardLocation) {
        this.poster = poster;
        this.target = target;
        this.reward = cloneItems(reward);
        this.boardLocation = boardLocation == null ? null : boardLocation.clone();
    }

    public UUID getPoster() {
        return poster;
    }

    public UUID getTarget() {
        return target;
    }

    public List<ItemStack> getReward() {
        return cloneItems(reward);
    }

    public Location getBoardLocation() {
        return boardLocation == null ? null : boardLocation.clone();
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

    private static List<ItemStack> cloneItems(List<ItemStack> source) {
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack item : source) {
            if (item != null && !item.getType().isAir()) {
                copy.add(item.clone());
            }
        }
        return Collections.unmodifiableList(copy);
    }
}
