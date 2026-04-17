package fr.jachou.bountyboard.managers;

import fr.jachou.bountyboard.BountyBoardPlugin;
import fr.jachou.bountyboard.api.models.BountyEntry;
import fr.jachou.bountyboard.utils.ItemUtils;
import java.util.Map;
import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class SignManager {
    private final BountyBoardPlugin plugin;
    private final NamespacedKey boardItemKey;

    public SignManager(BountyBoardPlugin plugin) {
        this.plugin = plugin;
        this.boardItemKey = new NamespacedKey(plugin, "board_bounty_id");
    }

    public ItemStack createBoardItem(BountyEntry entry) {
        ItemStack item = new ItemStack(Material.OAK_SIGN);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getMessages().raw("board.item-name", Map.of()));
            meta.setLore(plugin.getMessages().getList("board.item-lore", Map.of(
                "target", entry.getTargetName(),
                "reward", ItemUtils.describe(entry.getAllRewards())
            )));
            meta.getPersistentDataContainer().set(boardItemKey, PersistentDataType.STRING, entry.getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<String> readBoardItemId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        return Optional.ofNullable(container.get(boardItemKey, PersistentDataType.STRING));
    }

    public boolean updateSign(BountyEntry entry) {
        Location location = entry.getRawBoardLocation();
        if (location == null || location.getWorld() == null) {
            return false;
        }
        Block block = location.getBlock();
        if (!(block.getState() instanceof Sign sign)) {
            return false;
        }
        sign.setLine(0, ChatColor.DARK_RED + "WANTED");
        sign.setLine(1, ChatColor.WHITE + limit(entry.getTargetName(), 14));
        sign.setLine(2, ChatColor.GOLD + limit(entry.getTotalItemCount() + " items", 14));
        sign.setLine(3, colorStatus(entry));
        sign.update(true, false);
        return true;
    }

    public boolean isBountySign(Block block) {
        if (block == null || !(block.getState() instanceof Sign)) {
            return false;
        }
        return plugin.getBountyManager().findByBoardLocation(block.getLocation()).isPresent();
    }

    private String colorStatus(BountyEntry entry) {
        return switch (entry.getStatus()) {
            case ACTIVE -> ChatColor.GREEN + "ACTIVE";
            case PENDING -> ChatColor.YELLOW + "PENDING";
            case CLAIMED -> ChatColor.AQUA + "CLAIMED";
            case EXPIRED -> ChatColor.GRAY + "EXPIRED";
            case CANCELLED -> ChatColor.DARK_GRAY + "CANCELLED";
        };
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
