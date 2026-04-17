package fr.jachou.bountyboard.api.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class BountyExpiredEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID target;
    private final List<ItemStack> reward;
    private final long expirationDate;

    public BountyExpiredEvent(UUID target, List<ItemStack> reward, long expirationDate) {
        this.target = target;
        this.reward = cloneItems(reward);
        this.expirationDate = expirationDate;
    }

    public UUID getTarget() {
        return target;
    }

    public List<ItemStack> getReward() {
        return cloneItems(reward);
    }

    public long getExpirationDate() {
        return expirationDate;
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
