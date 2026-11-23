package org.Cry_Legende.sHSell.stats;

import net.brcdev.shopgui.event.ShopPostTransactionEvent;
import net.brcdev.shopgui.shop.ShopManager;
import net.brcdev.shopgui.shop.ShopTransactionResult;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Nombre de ventes réussies de chaque joueur (une vente = une transaction SELL ou SELL_ALL payée), lu par le
 * placeholder %shsell_ventes%, par exemple pour l'étape « vendre » du tutoriel. Gardé dans ventes.yml.
 */
public final class SalesCounter implements Listener {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Integer> counts = new ConcurrentHashMap<>();
    private volatile boolean dirty;

    public SalesCounter(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "ventes.yml");
    }

    public int get(UUID player) {
        return counts.getOrDefault(player, 0);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPostTransaction(ShopPostTransactionEvent event) {
        ShopTransactionResult result = event.getResult();
        Player player = result.getPlayer();
        ShopManager.ShopAction action = result.getShopAction();
        if (player == null || result.getResult() != ShopTransactionResult.ShopTransactionResultType.SUCCESS
                || result.getPrice() <= 0
                || action != ShopManager.ShopAction.SELL && action != ShopManager.ShopAction.SELL_ALL) {
            return;
        }
        counts.merge(player.getUniqueId(), 1, Integer::sum);
        dirty = true;
    }

    public void load() {
        if (!file.exists()) {
            return;
        }
        ConfigurationSection sec = YamlConfiguration.loadConfiguration(file).getConfigurationSection("joueurs");
        if (sec == null) {
            return;
        }
        for (String key : sec.getKeys(false)) {
            try {
                counts.put(UUID.fromString(key), sec.getInt(key));
            } catch (IllegalArgumentException ignored) {
                // ligne abîmée : ignorée
            }
        }
    }

    /** Écrit ventes.yml s'il a changé ; appelable hors du thread principal. */
    public synchronized void save() {
        if (!dirty) {
            return;
        }
        dirty = false;
        Map<UUID, Integer> copy = new HashMap<>(counts);
        YamlConfiguration out = new YamlConfiguration();
        copy.forEach((id, n) -> out.set("joueurs." + id, n));
        try {
            out.save(file);
        } catch (IOException e) {
            dirty = true;
            plugin.getLogger().log(Level.WARNING, "ventes.yml impossible à écrire", e);
        }
    }
}
