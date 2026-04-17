package fr.jachou.epitaph.managers;

import fr.jachou.epitaph.api.models.Grave;
import fr.jachou.epitaph.utils.LocationUtil;
import fr.jachou.epitaph.utils.TextUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class BookManager {
    private final GraveManager graveManager;

    public BookManager(GraveManager graveManager) {
        this.graveManager = graveManager;
    }

    public ItemStack createBook(UUID playerId) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        if (!(book.getItemMeta() instanceof BookMeta meta)) {
            return book;
        }
        List<Grave> history = new ArrayList<>(graveManager.getHistory(playerId));
        history.sort(Comparator.comparing(Grave::getCreatedAt).reversed());
        String ownerName = history.isEmpty() ? "Inconnu" : history.get(0).getOwnerName();
        meta.setTitle("Livre des morts");
        meta.setAuthor("Epitaph");
        List<String> pages = new ArrayList<>();
        pages.add("Livre des morts\n\n" + ownerName + "\nTombes connues: " + history.size());
        for (Grave grave : history.stream().limit(20).toList()) {
            StringBuilder page = new StringBuilder();
            page.append(grave.getOwnerName()).append("\n")
                    .append(TextUtil.shortDate(grave.getCreatedAt())).append("\n")
                    .append("Etat: ").append(grave.getState()).append("\n")
                    .append(LocationUtil.display(grave.getLocation())).append("\n\n")
                    .append("Cause: ").append(grave.getDeathCause()).append("\n");
            if (!grave.getLastWords().isBlank()) {
                page.append("\n\"").append(TextUtil.fit(grave.getLastWords(), 120)).append("\"");
            }
            if (!grave.getContextLines().isEmpty()) {
                page.append("\n\n").append(String.join("\n", grave.getContextLines()));
            }
            pages.add(page.toString());
        }
        meta.setPages(pages);
        book.setItemMeta(meta);
        return book;
    }
}
