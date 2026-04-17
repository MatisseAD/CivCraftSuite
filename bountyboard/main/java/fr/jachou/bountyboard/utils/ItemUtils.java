package fr.jachou.bountyboard.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ItemUtils {
    private ItemUtils() {
    }

    public static List<ItemStack> cloneNonAir(List<ItemStack> items) {
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack item : items) {
            if (isUsable(item)) {
                copy.add(item.clone());
            }
        }
        return copy;
    }

    public static boolean isUsable(ItemStack item) {
        return item != null && item.getType() != Material.AIR && !item.getType().isAir() && item.getAmount() > 0;
    }

    public static int countItems(List<ItemStack> items) {
        return items.stream().filter(ItemUtils::isUsable).mapToInt(ItemStack::getAmount).sum();
    }

    public static String describe(List<ItemStack> items) {
        Map<Material, Integer> counts = new HashMap<>();
        for (ItemStack item : items) {
            if (isUsable(item)) {
                counts.merge(item.getType(), item.getAmount(), Integer::sum);
            }
        }
        if (counts.isEmpty()) {
            return "0 item";
        }
        List<String> parts = new ArrayList<>();
        counts.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> parts.add(entry.getValue() + " " + formatMaterial(entry.getKey())));
        return String.join(", ", parts);
    }

    public static void giveOrDrop(Player player, List<ItemStack> items) {
        Location dropLocation = player.getLocation();
        for (ItemStack item : cloneNonAir(items)) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            for (ItemStack leftover : overflow.values()) {
                player.getWorld().dropItemNaturally(dropLocation, leftover);
            }
        }
    }

    private static String formatMaterial(Material material) {
        String normalized = material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        StringBuilder builder = new StringBuilder(normalized.length());
        boolean upperNext = true;
        for (char character : normalized.toCharArray()) {
            if (upperNext && Character.isLetter(character)) {
                builder.append(Character.toUpperCase(character));
                upperNext = false;
            } else {
                builder.append(character);
            }
            if (character == ' ') {
                upperNext = true;
            }
        }
        return builder.toString();
    }
}
