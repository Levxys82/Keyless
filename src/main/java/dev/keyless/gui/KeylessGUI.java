package dev.keyless.gui;

import dev.keyless.KeylessPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Management GUI Panel — 1.8+ Compatible.
 * Balanced, Symmetrical, and Professional.
 */
@SuppressWarnings("deprecation")
public class KeylessGUI {

    private final KeylessPlugin plugin;

    public KeylessGUI(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, c("&8&lKeyless &7— &bAdmin Panel"));

        // --- ROW 1: INFO ---
        setItem(inv, 4, mat("NETHER_STAR", "NETHER_STAR"),
                "&b&lKeyless v2.0.0",
                "&7Platform: &e" + detectPlatform(),
                "&7Registered Users: &e" + plugin.getAccountManager().getCount(),
                "&7MC Version: &e1." + dev.keyless.compat.VersionHelper.getMinor(),
                "",
                "&aWelcome to the management panel.");

        // --- ROW 3: CORE SETTINGS (Symmetrical: 20-22-24) ---
        String loginType = plugin.getConfigManager().getLoginType();
        setItem(inv, 20, mat("GRASS_BLOCK", "GRASS"),
                "&e&lLogin Type: &f" + loginType,
                "&7Where should players go after login?",
                "",
                (loginType.equals("WORLD") ? "&a▶ " : "&7  ") + "&fWORLD &7- Same server teleport",
                (loginType.equals("SERVER") ? "&a▶ " : "&7  ") + "&fSERVER &7- Bungee/Velocity",
                (loginType.equals("DISABLED") ? "&a▶ " : "&7  ") + "&fDISABLED &7- No teleport (Test)",
                "",
                "&b[ Click: Switch Mode ]");

        boolean premiumEnabled = plugin.getConfigManager().isPremiumEnabled();
        setItem(inv, 22, premiumEnabled ? mat("DIAMOND", "DIAMOND") : mat("COAL", "COAL"),
                "&b&lPremium System: " + (premiumEnabled ? "&aEnabled" : "&cDisabled"),
                "&7Premium users login automatically.",
                "&7Only works on online-mode servers.",
                "",
                "&7Status: " + (premiumEnabled ? "&aActive" : "&cInactive"),
                "",
                "&b[ Click: Toggle ]");

        boolean emailEnabled = plugin.getConfigManager().isEmailRequested();
        setItem(inv, 24, mat("PAPER", "PAPER"),
                "&6&lEmail System: " + (emailEnabled ? "&aEnabled" : "&cDisabled"),
                "&7Request email during registration?",
                "",
                "&7Status: " + (emailEnabled ? "&aActive" : "&cInactive"),
                "",
                "&b[ Click: Toggle ]");

        // --- ROW 4: PROTECTION & VISUALS (Symmetrical: 29-31-33) ---
        boolean allowMove = plugin.getConfigManager().isAllowMovement();
        setItem(inv, 29, mat("LEATHER_BOOTS", "LEATHER_BOOTS"),
                "&d&lMovement Control: " + (allowMove ? "&aAllowed" : "&cLocked"),
                "&7Can players move before login?",
                "",
                "&7Status: " + (allowMove ? "&aFree Move" : "&cMovement Blocked"),
                "",
                "&b[ Click: Toggle ]");

        boolean bossBar = plugin.getEffectsManager().isBossBarEnabled();
        setItem(inv, 31, mat("CYAN_STAINED_GLASS", "STAINED_GLASS"),
                "&3&lBossBar: " + (bossBar ? "&aON" : "&cOFF"),
                "&7Countdown bar at the top.",
                "&7(Requires 1.9+)",
                "",
                "&b[ Click: Toggle ]");

        boolean allowLook = plugin.getConfigManager().isAllowLookAround();
        setItem(inv, 33, mat("ENDER_EYE", "EYE_OF_ENDER"),
                "&d&lLook Control: " + (allowLook ? "&aAllowed" : "&cLocked"),
                "&7Can players look around before login?",
                "",
                "&7Status: " + (allowLook ? "&aFree Look" : "&cLook Blocked"),
                "",
                "&b[ Click: Toggle ]");

        // --- ROW 5: SECURITY & WORLD (Symmetrical: 38-40-42) ---
        setItem(inv, 38, mat("IRON_SWORD", "IRON_SWORD"),
                "&c&lSecurity Settings",
                "&7Max Attempts: &e" + plugin.getConfigManager().getMaxAttempts(),
                "&7Timeout: &e" + plugin.getConfigManager().getLoginTimeout() + "s",
                "&7Min Password: &e" + plugin.getConfigManager().getMinPassLen(),
                "&7Max Password: &e" + plugin.getConfigManager().getMaxPassLen(),
                "&7BCrypt Cost: &e" + plugin.getConfigManager().getBcryptCost(),
                "",
                "&8Manage via config.yml");

        boolean lwLoaded = plugin.getLoginWorldManager().getLoginWorld() != null;
        setItem(inv, 40, mat("COMPASS", "COMPASS"),
                "&d&lLoginWorld Status",
                "&7World Name: &e" + plugin.getConfigManager().getLoginWorldName(),
                "&7Status: " + (lwLoaded ? "&aLoaded" : "&cError"),
                "&7Type: &eVoid (Keyless Native)",
                "&7Mode: &e" + plugin.getConfigManager().getLoginType());

        setItem(inv, 42, mat("BOOK", "BOOK"),
                "&7&lQuick Help",
                "&f/kl reload &7- Reload files",
                "&f/kl menu &7- Open this panel",
                "&f/kaadmin setpassword <user> <pass>",
                "&f/kaadmin unregister <user>",
                "",
                "&e&oSkyWind Legacy &7- dev.keyless");

        // --- ROW 6: ACTIONS (Symmetrical Corners: 45-53) ---
        setItem(inv, 45, mat("REDSTONE", "REDSTONE"),
                "&c&lReload Config",
                "&7Reloads all .yml files.",
                "&7(config, messages, effects)",
                "",
                "&b[ Click: Reload ]");

        setItem(inv, 53, mat("BARRIER", "BARRIER"),
                "&c&lClose",
                "&7Close this window.");

        fillEdges(inv);
        player.openInventory(inv);
    }

    public void handleClick(Player player, int slot) {
        switch (slot) {
            case 20: toggleLoginType(player);   break;
            case 22: togglePremium(player);     break;
            case 24: toggleEmail(player);       break;
            case 29: toggleMovement(player);    break;
            case 31: toggleBossBar(player);     break;
            case 33: toggleLookAround(player);  break;
            case 45: doReload(player);          break;
            case 53: player.closeInventory();   break;
        }
    }

    private void toggleLoginType(Player player) {
        String current = plugin.getConfigManager().getLoginType();
        String next = current.equals("WORLD") ? "SERVER" : (current.equals("SERVER") ? "DISABLED" : "WORLD");
        plugin.getConfigManager().getCfg().set("login-type", next);
        saveAndRefresh(player);
        player.sendMessage(c("&7Login type set to: &e" + next));
    }

    private void togglePremium(Player player) {
        plugin.getConfigManager().getCfg().set("premium.enabled", !plugin.getConfigManager().isPremiumEnabled());
        saveAndRefresh(player);
    }

    private void toggleEmail(Player player) {
        plugin.getConfigManager().getCfg().set("email.request-on-register", !plugin.getConfigManager().isEmailRequested());
        saveAndRefresh(player);
    }

    private void toggleMovement(Player player) {
        plugin.getConfigManager().getCfg().set("protection.allow-movement", !plugin.getConfigManager().isAllowMovement());
        saveAndRefresh(player);
    }

    private void toggleLookAround(Player player) {
        plugin.getConfigManager().getCfg().set("protection.allow-look-around", !plugin.getConfigManager().isAllowLookAround());
        saveAndRefresh(player);
    }

    private void toggleBossBar(Player player) {
        plugin.getEffectsManager().getCfg().set("bossbar.enabled", !plugin.getEffectsManager().isBossBarEnabled());
        saveEffects(); 
        plugin.getEffectsManager().reload(); 
        openMainMenu(player);
    }

    private void saveAndRefresh(Player player) {
        saveConfig(); 
        reloadConfig(); 
        openMainMenu(player);
    }

    private void doReload(Player player) {
        plugin.getConfigManager().reload();
        plugin.getMessagesManager().reload();
        plugin.getEffectsManager().reload();
        player.sendMessage(c("&a&lKeyless &7- All configurations reloaded!"));
        openMainMenu(player);
    }

    private void saveConfig() {
        try { plugin.saveConfig(); }
        catch (Exception e) { plugin.getLogger().warning("Failed to save config.yml"); }
    }

    private void saveEffects() {
        try { plugin.getEffectsManager().getCfg().save(new java.io.File(plugin.getDataFolder(), "effects.yml")); }
        catch (Exception e) { plugin.getLogger().warning("Failed to save effects.yml"); }
    }

    private void reloadConfig() { plugin.getConfigManager().reload(); }

    private void setItem(Inventory inv, int slot, Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta  = item.getItemMeta();
        if (meta == null) return;
        meta.setDisplayName(c(name));
        List<String> loreList = new ArrayList<>();
        for (String l : lore) loreList.add(c(l));
        meta.setLore(loreList);
        item.setItemMeta(meta);
        inv.setItem(slot, item);
    }

    private void fillEdges(Inventory inv) {
        ItemStack glass = new ItemStack(mat("GRAY_STAINED_GLASS_PANE", "STAINED_GLASS_PANE"), 1, (short) 7);
        ItemMeta meta = glass.getItemMeta();
        if (meta != null) { meta.setDisplayName(" "); glass.setItemMeta(meta); }
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, glass);
        }
    }

    private Material mat(String modern, String legacy) {
        try { return Material.valueOf(modern); }
        catch (IllegalArgumentException e) {
            try { return Material.valueOf(legacy); }
            catch (IllegalArgumentException e2) { return Material.STONE; }
        }
    }

    private String c(String text) { return ChatColor.translateAlternateColorCodes('&', text); }

    private String detectPlatform() {
        String name = Bukkit.getServer().getName();
        if (name.contains("Purpur")) return "Purpur";
        if (name.contains("Paper"))  return "Paper";
        if (name.contains("Spigot")) return "Spigot";
        return "Bukkit";
    }
}