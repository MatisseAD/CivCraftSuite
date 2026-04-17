package fr.jachou.witness.utils;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.WitnessInfo;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class BookUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        .withZone(ZoneId.systemDefault());

    private final WitnessPlugin plugin;
    private final NamespacedKey reportKey;
    private final NamespacedKey criminalKey;
    private final NamespacedKey typeKey;
    private final NamespacedKey severityKey;

    public BookUtil(WitnessPlugin plugin) {
        this.plugin = plugin;
        this.reportKey = new NamespacedKey(plugin, "report_id");
        this.criminalKey = new NamespacedKey(plugin, "criminal_uuid");
        this.typeKey = new NamespacedKey(plugin, "crime_type");
        this.severityKey = new NamespacedKey(plugin, "severity");
    }

    public ItemStack createReportBook(CrimeRecord record, boolean revealWitnesses) {
        ItemStack item = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) item.getItemMeta();
        if (meta == null) {
            return item;
        }
        meta.setTitle(plugin.getMessages().raw("report.book-title", Map.of("report_id", record.getReportId())));
        meta.setAuthor(plugin.getMessages().raw("report.book-author", Map.of()));
        meta.addPage(buildPage(record, revealWitnesses));
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(reportKey, PersistentDataType.STRING, record.getReportId());
        container.set(criminalKey, PersistentDataType.STRING, record.getCriminal().toString());
        container.set(typeKey, PersistentDataType.STRING, record.getCrimeType().name());
        container.set(severityKey, PersistentDataType.STRING, record.getSeverity().name());
        item.setItemMeta(meta);
        return item;
    }

    public Optional<String> readReportId(ItemStack item) {
        if (item == null || item.getType() != Material.WRITTEN_BOOK || !item.hasItemMeta()) {
            return Optional.empty();
        }
        BookMeta meta = (BookMeta) item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(meta.getPersistentDataContainer().get(reportKey, PersistentDataType.STRING));
    }

    private String buildPage(CrimeRecord record, boolean revealWitnesses) {
        String witnesses = revealWitnesses
            ? record.getWitnesses().stream().map(WitnessInfo::getName).collect(Collectors.joining(", "))
            : "[ANONYMES] x" + record.getWitnessCount();
        return "RAPPORT DE CRIME #" + record.getReportId() + "\n\n"
            + "Date: " + DATE_FORMAT.format(Instant.ofEpochMilli(record.getCreatedAt())) + "\n"
            + "Crime: " + record.getCrimeType().getDisplayName() + "\n"
            + "Gravite: " + record.getSeverity().name() + "\n"
            + "Criminel: " + record.getCriminalName() + "\n"
            + "Victime: " + record.getVictimName() + "\n"
            + "Lieu: " + LocationUtil.format(record.getRawLocation()) + "\n"
            + "Temoins: " + witnesses + "\n"
            + "Statut: " + record.getStatus() + "\n\n"
            + "Ce rapport peut etre depose au Tribunal ou echange contre une prime aupres d'un BountyBoard.";
    }
}
