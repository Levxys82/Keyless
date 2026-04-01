package dev.keyless.listeners;

import dev.keyless.KeylessPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Chat dinleyici — AsyncPlayerChatEvent kullanır.
 * Bukkit, Spigot, Paper 1.8-1.21+ ve Purpur'da çalışır.
 * (Paper 1.19+ bu eventi deprecated etmiş olsa da hâlâ çalışır.)
 */
@SuppressWarnings("deprecation")
public class ChatListener implements Listener {

    private final KeylessPlugin plugin;

    public ChatListener(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getSessionManager().has(player.getUniqueId())) return;

        // Mesajı iptal et — sunucuya/diğer oyunculara gitmesin
        event.setCancelled(true);

        final String message = event.getMessage();

        // Async thread'den main thread'e geç
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getAuthHandler().handleChat(player, message);
            }
        });
    }
}
