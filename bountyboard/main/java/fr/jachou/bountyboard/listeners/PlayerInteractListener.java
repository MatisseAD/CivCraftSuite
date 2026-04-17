package fr.jachou.bountyboard.listeners;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyToken;
import fr.jachou.bountyboard.utils.ItemUtils;
import java.util.Map;
import java.util.Optional;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class PlayerInteractListener implements Listener {
    private final BountyBoardPlugin plugin;

    public PlayerInteractListener(BountyBoardPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBoardPlace(BlockPlaceEvent event) {
        Optional<String> bountyId = plugin.getSignManager().readBoardItemId(event.getItemInHand());
        if (bountyId.isEmpty()) {
            return;
        }
        if (!(event.getBlockPlaced().getState() instanceof Sign)) {
            event.setCancelled(true);
            plugin.getMessages().send(event.getPlayer(), "board.invalid");
            return;
        }
        boolean attached = plugin.getBountyManager().attachBoard(event.getPlayer(), bountyId.get(), event.getBlockPlaced().getLocation());
        if (!attached) {
            event.setCancelled(true);
            plugin.getMessages().send(event.getPlayer(), "board.invalid");
            return;
        }
        plugin.getBountyManager().getById(bountyId.get()).ifPresent(entry ->
            plugin.getMessages().send(event.getPlayer(), "board.placed", Map.of("target", entry.getTargetName())));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || !(block.getState() instanceof Sign)) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        Optional<BountyToken> token = plugin.getTokenManager().readToken(item);
        if (token.isPresent()) {
            event.setCancelled(true);
            boolean claimed = plugin.getBountyManager().claimWithToken(player, token.get(), block.getLocation());
            if (!claimed) {
                plugin.getMessages().send(player, "token.invalid");
                return;
            }
            consumeOne(player, item);
            Optional<BountyEntry> entry = plugin.getBountyManager().getById(token.get().getBountyId());
            plugin.getMessages().send(player, "claim.success", Map.of(
                "reward", entry.map(value -> ItemUtils.describe(value.getAllRewards())).orElse("recompense")
            ));
            return;
        }
        Optional<BountyEntry> bounty = plugin.getBountyManager().findByBoardLocation(block.getLocation());
        if (bounty.isPresent()) {
            event.setCancelled(true);
            plugin.getMessages().send(player, "board.info", Map.of(
                "target", bounty.get().getTargetName(),
                "reward", ItemUtils.describe(bounty.get().getAllRewards()),
                "status", bounty.get().getStatus().name()
            ));
        }
    }

    private void consumeOne(Player player, ItemStack item) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        if (item.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            item.setAmount(item.getAmount() - 1);
        }
        player.updateInventory();
    }
}
