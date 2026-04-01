package dev.keyless.listeners;

import dev.keyless.KeylessPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;

import java.util.List;

/**
 * Giriş yapmamış oyuncuları koruma — 1.8+ uyumlu.
 * Hareket, bakış ve komut kısıtlamaları config.yml üzerinden ayarlanır.
 */
public class ProtectionListener implements Listener {

    private final KeylessPlugin plugin;

    public ProtectionListener(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean notAuthenticated(Player player) {
        if (plugin.getConfigManager().isLoginDisabled()) return false;
        return !plugin.getSessionManager().isLoggedIn(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!notAuthenticated(player)) return;

        org.bukkit.Location from = event.getFrom();
        org.bukkit.Location to   = event.getTo();
        if (to == null) return;

        boolean posChanged = from.getBlockX() != to.getBlockX()
                          || from.getBlockY() != to.getBlockY()
                          || from.getBlockZ() != to.getBlockZ();

        boolean lookChanged = from.getYaw() != to.getYaw()
                           || from.getPitch() != to.getPitch();

        boolean allowMove  = plugin.getConfigManager().isAllowMovement();
        boolean allowLook  = plugin.getConfigManager().isAllowLookAround();

        // Her iki şey de serbest → hiçbir şey yapma
        if (allowMove && allowLook) return;

        org.bukkit.Location fixed = from.clone();

        if (!allowMove && !allowLook) {
            // İkisi de engellendi — konumu ve bakışı sabitle
            if (posChanged || lookChanged) {
                event.setTo(fixed);
            }
            return;
        }

        if (!allowMove && posChanged) {
            // Sadece konum engellendi; bakış serbest
            fixed.setYaw(to.getYaw());
            fixed.setPitch(to.getPitch());
            event.setTo(fixed);
            return;
        }

        if (!allowLook && lookChanged && !posChanged) {
            // Sadece bakış engellendi; konum serbest
            event.setTo(fixed);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!notAuthenticated(player)) return;
        if (player.hasPermission("keyless.admin")) return;

        // İzin verilen komutları kontrol et
        String typed = event.getMessage().toLowerCase().split(" ")[0];
        List<String> allowed = plugin.getConfigManager().getAllowedCommands();
        for (String cmd : allowed) {
            if (typed.equals(cmd) || typed.equals(cmd + ":")) return; // izinli
        }

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (!notAuthenticated((Player) event.getWhoClicked())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (!notAuthenticated((Player) event.getEntity())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFood(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (!notAuthenticated((Player) event.getEntity())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(PlayerPickupItemEvent event) {
        if (!notAuthenticated(event.getPlayer())) return;
        event.setCancelled(true);
    }
}
