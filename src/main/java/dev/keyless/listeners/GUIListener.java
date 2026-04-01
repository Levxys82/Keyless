package dev.keyless.listeners;

import dev.keyless.KeylessPlugin;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GUIListener implements Listener {

    private static final String GUI_TITLE_CONTAINS = "Keyless";
    private final KeylessPlugin plugin;

    public GUIListener(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        String title = ChatColor.stripColor(event.getView().getTitle());
        if (!title.contains(GUI_TITLE_CONTAINS)) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        final int slot = event.getRawSlot();
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) plugin.getKeylessGUI().handleClick(player, slot);
        });
    }
}
