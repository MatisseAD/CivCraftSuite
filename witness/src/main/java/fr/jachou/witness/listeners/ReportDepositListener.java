package fr.jachou.witness.listeners;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import java.util.Map;
import java.util.Optional;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class ReportDepositListener implements Listener {
    private final WitnessPlugin plugin;

    public ReportDepositListener(WitnessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onReportDeposit(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getClickedBlock() == null || !(event.getClickedBlock().getState() instanceof Sign)) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        Optional<String> reportId = plugin.getReportManager().getBookUtil().readReportId(item);
        if (reportId.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        if (!plugin.getIntegrationManager().isBountyBoardEnabled()) {
            plugin.getMessages().send(player, "report.bounty-unavailable");
            return;
        }
        Optional<CrimeRecord> record = plugin.getRecordManager().findByReportId(reportId.get());
        if (record.isEmpty()) {
            plugin.getMessages().send(player, "report.missing");
            return;
        }
        if (!plugin.getIntegrationManager().getBountyBoard().createManualBounty(player, record.get())) {
            plugin.getMessages().send(player, "report.bounty-unavailable");
            return;
        }
        consumeOne(player, item);
        plugin.getMessages().send(player, "report.bounty-created", Map.of("criminal", record.get().getCriminalName()));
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
