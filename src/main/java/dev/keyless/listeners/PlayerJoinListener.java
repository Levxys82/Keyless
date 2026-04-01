package dev.keyless.listeners;

import dev.keyless.KeylessPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerJoinListener implements Listener {

    private final KeylessPlugin plugin;

    public PlayerJoinListener(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        final org.bukkit.entity.Player player = event.getPlayer();
        // 1 tick geciktir: oyuncu tam bağlandıktan sonra işle
        org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) plugin.getAuthHandler().handleJoin(player);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.getAuthHandler().handleQuit(event.getPlayer());
    }
}
