package fr.jachou.bountyboard.listeners;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyToken;
import fr.jachou.bountyboard.utils.ItemUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {
    private final BountyBoardPlugin plugin;

    public PlayerDeathListener(BountyBoardPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player target = event.getEntity();
        Player killer = target.getKiller();
        if (killer == null || killer.getUniqueId().equals(target.getUniqueId())) {
            return;
        }
        Optional<BountyEntry> bounty = plugin.getBountyManager().getActiveBounty(target.getUniqueId());
        if (bounty.isEmpty()) {
            return;
        }
        ItemUtils.giveOrDrop(killer, List.of(plugin.getTokenManager().createToken(bounty.get(), killer.getUniqueId(), BountyToken.Type.KILL)));
        plugin.getMessages().send(killer, "token.given", Map.of("target", bounty.get().getTargetName()));
    }
}
