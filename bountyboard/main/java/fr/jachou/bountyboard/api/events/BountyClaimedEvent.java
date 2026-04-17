package fr.jachou.bountyboard.api.events;

import fr.jachou.bountyboard.api.models.BountyToken;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class BountyClaimedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID hunter;
    private final UUID target;
    private final List<ItemStack> reward;
    private final BountyToken token;

    public BountyClaimedEvent(UUID hunter, UUID target, List<ItemStack> reward, BountyToken token) {
        this.hunter = hunter;
        this.target = target;
        this.reward = cloneItems(reward);
        this.token = token;
    }

    public UUID getHunter() {
        return hunter;
    }

    public UUID getTarget() {
        return target;
    }

    public List<ItemStack> getReward() {
        return cloneItems(reward);
    }

    public BountyToken getToken() {
        return token;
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
