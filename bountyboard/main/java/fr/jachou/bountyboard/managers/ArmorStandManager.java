package fr.jachou.bountyboard.managers;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.api.models.BountyStatus;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

public class ArmorStandManager {
    private final BountyBoardPlugin plugin;
    private final NamespacedKey bountyKey;

    public ArmorStandManager(BountyBoardPlugin plugin) {
        this.plugin = plugin;
        this.bountyKey = new NamespacedKey(plugin, "head_bounty_id");
    }

    public void refresh(BountyEntry entry) {
        remove(entry);
        if (!plugin.getConfig().getBoolean("bountyboard.show_player_head", true) || entry.getStatus() != BountyStatus.ACTIVE) {
            return;
        }
        Location boardLocation = entry.getRawBoardLocation();
        if (boardLocation == null || boardLocation.getWorld() == null) {
            return;
        }
        Location spawnLocation = boardLocation.clone().add(0.5, 1.35, 0.5);
        boardLocation.getWorld().spawn(spawnLocation, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setSmall(true);
            stand.setMarker(true);
            stand.setInvulnerable(true);
            stand.setSilent(true);
            stand.getPersistentDataContainer().set(bountyKey, PersistentDataType.STRING, entry.getId());
            stand.getEquipment().setHelmet(createHead(entry));
        });
    }

    public void remove(BountyEntry entry) {
        Location boardLocation = entry.getRawBoardLocation();
        if (boardLocation == null || boardLocation.getWorld() == null) {
            return;
        }
        for (Entity entity : boardLocation.getWorld().getNearbyEntities(boardLocation.clone().add(0.5, 1.35, 0.5), 2.0, 2.0, 2.0)) {
            if (entity instanceof ArmorStand stand
                && entry.getId().equals(stand.getPersistentDataContainer().get(bountyKey, PersistentDataType.STRING))) {
                stand.remove();
            }
        }
    }

    public void refreshAll() {
        for (BountyEntry entry : plugin.getBountyManager().getAllBounties()) {
            if (entry.getStatus() == BountyStatus.ACTIVE) {
                refresh(entry);
            }
        }
    }

    private ItemStack createHead(BountyEntry entry) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer(entry.getTarget()));
            head.setItemMeta(meta);
        }
        return head;
    }
}
