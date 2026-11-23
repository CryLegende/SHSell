package org.Cry_Legende.sHSell.stats;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.java.JavaPlugin;

/** %shsell_ventes% : nombre de ventes réussies du joueur. Chargée seulement si PlaceholderAPI est là. */
public final class SellExpansion extends PlaceholderExpansion {

    private final JavaPlugin plugin;
    private final SalesCounter counter;

    public SellExpansion(JavaPlugin plugin, SalesCounter counter) {
        this.plugin = plugin;
        this.counter = counter;
    }

    @Override
    public String getIdentifier() {
        return "shsell";
    }

    @Override
    public String getAuthor() {
        return "Cry_Legende";
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return "";
        }
        return params.equalsIgnoreCase("ventes") ? Integer.toString(counter.get(player.getUniqueId())) : null;
    }
}
