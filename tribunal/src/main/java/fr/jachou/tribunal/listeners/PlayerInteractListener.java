package fr.jachou.tribunal.listeners;

import fr.jachou.tribunal.TribunalPlugin;
import fr.jachou.tribunal.api.models.JuryChoice;
import fr.jachou.tribunal.api.models.Trial;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlayerInteractListener implements Listener {
    private final TribunalPlugin plugin;

    public PlayerInteractListener(TribunalPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (block.getType() == Material.LECTERN && player.hasPermission("tribunal.judge")) {
            plugin.getTrialManager().getActiveTrial(player.getUniqueId()).ifPresent(trial ->
                plugin.getMessages().send(player, "status.line", java.util.Map.of(
                    "id", trial.getId(),
                    "accused", trial.getDossier().getAccusedName(),
                    "plaintiff", trial.getDossier().getPlaintiffName(),
                    "status", trial.getStatus().name(),
                    "evidence", String.valueOf(trial.getDossier().getWitnessReports().size())
                )));
            return;
        }
        if (block.getType() == Material.RED_WOOL || block.getType() == Material.GREEN_WOOL) {
            Optional<Trial> optional = plugin.getTrialManager().getActiveTrial(player.getUniqueId());
            if (optional.isEmpty()) {
                return;
            }
            Trial trial = optional.get();
            JuryChoice choice = block.getType() == Material.RED_WOOL ? JuryChoice.GUILTY : JuryChoice.INNOCENT;
            if (plugin.getJuryManager().vote(player, trial, choice)) {
                event.setCancelled(true);
                plugin.getMessages().send(player, "jury.vote");
            }
        }
    }
}
