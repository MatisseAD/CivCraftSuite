package fr.jachou.reputation.managers;

import fr.jachou.reputation.ReputationPlugin;
import fr.jachou.reputation.api.models.PlayerReputation;
import fr.jachou.reputation.api.models.ReputationTier;
import fr.jachou.reputation.utils.TextUtil;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class SignManager {
    private final ReputationPlugin plugin;
    private final NamespacedKey itemTargetKey;
    private final NamespacedKey signTargetKey;

    public SignManager(ReputationPlugin plugin) {
        this.plugin = plugin;
        this.itemTargetKey = new NamespacedKey(plugin, "reputation_sign_target");
        this.signTargetKey = new NamespacedKey(plugin, "target_uuid");
    }

    public ItemStack createSignItem(UUID target) {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(target);
        String name = offlinePlayer.getName() == null ? target.toString() : offlinePlayer.getName();
        ItemStack item = new ItemStack(Material.OAK_SIGN);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getMessages().raw("sign.item-name", Map.of()));
            meta.setLore(plugin.getMessages().getList("sign.item-lore", Map.of("target", name)));
            meta.getPersistentDataContainer().set(itemTargetKey, PersistentDataType.STRING, target.toString());
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<UUID> readItemTarget(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        String value = meta.getPersistentDataContainer().get(itemTargetKey, PersistentDataType.STRING);
        return value == null ? Optional.empty() : Optional.of(UUID.fromString(value));
    }

    public void bindSign(Sign sign, UUID target) {
        TileState tileState = (TileState) sign;
        tileState.getPersistentDataContainer().set(signTargetKey, PersistentDataType.STRING, target.toString());
        tileState.update(true, false);
        updateSign(sign, target);
    }

    public Optional<UUID> readSignTarget(Sign sign) {
        TileState tileState = (TileState) sign;
        String value = tileState.getPersistentDataContainer().get(signTargetKey, PersistentDataType.STRING);
        return value == null ? Optional.empty() : Optional.of(UUID.fromString(value));
    }

    public void updateSign(Sign sign, UUID target) {
        PlayerReputation reputation = plugin.getReputationManager().getOrCreate(target, null);
        ReputationTier tier = plugin.getTierManager().getTier(reputation.getScore());
        sign.setLine(0, ChatColor.DARK_PURPLE + "REPUTATION");
        sign.setLine(1, ChatColor.WHITE + TextUtil.limit(reputation.getPlayerName(), 14));
        sign.setLine(2, ChatColor.GRAY + "Score: " + ChatColor.WHITE + reputation.getScore());
        sign.setLine(3, tier.getNametagColor() + TextUtil.limit(tier.getDisplayName(), 14));
        sign.update(true, false);
    }

    public void refreshAllLoaded() {
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            for (org.bukkit.Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Sign sign) {
                        readSignTarget(sign).ifPresent(target -> updateSign(sign, target));
                    }
                }
            }
        }
    }

    public boolean isReputationSign(Block block) {
        if (block == null || !(block.getState() instanceof Sign sign)) {
            return false;
        }
        return readSignTarget(sign).isPresent();
    }
}
