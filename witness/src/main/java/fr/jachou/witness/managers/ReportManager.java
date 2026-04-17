package fr.jachou.witness.managers;

import fr.jachou.witness.WitnessPlugin;
import fr.jachou.witness.api.events.ReportCreatedEvent;
import fr.jachou.witness.api.models.CrimeRecord;
import fr.jachou.witness.api.models.CrimeReport;
import fr.jachou.witness.utils.BookUtil;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ReportManager {
    private final WitnessPlugin plugin;
    private final BookUtil bookUtil;

    public ReportManager(WitnessPlugin plugin) {
        this.plugin = plugin;
        this.bookUtil = new BookUtil(plugin);
    }

    public void distributeReports(CrimeRecord record) {
        boolean revealWitnesses = plugin.getConfig().getBoolean("witness.reveal_witnesses", false);
        ItemStack book = bookUtil.createReportBook(record, revealWitnesses);
        for (fr.jachou.witness.api.models.WitnessInfo witnessInfo : record.getWitnesses()) {
            Player witness = Bukkit.getPlayer(witnessInfo.getUniqueId());
            if (witness == null) {
                continue;
            }
            witness.getInventory().addItem(book.clone()).values()
                .forEach(leftover -> witness.getWorld().dropItemNaturally(witness.getLocation(), leftover));
        }
        Bukkit.getPluginManager().callEvent(new ReportCreatedEvent(new CrimeReport(record), record.getCriminal(), record.getWitnesses(), record.getCrimeType()));
    }

    public BookUtil getBookUtil() {
        return bookUtil;
    }
}
