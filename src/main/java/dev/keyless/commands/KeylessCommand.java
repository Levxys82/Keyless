package dev.keyless.commands;

import dev.keyless.KeylessPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class KeylessCommand implements CommandExecutor, TabCompleter {

    private final KeylessPlugin plugin;

    public KeylessCommand(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("keyless.admin")) {
            sender.sendMessage(plugin.getMessagesManager().get("no-permission"));
            return true;
        }

        if (args.length == 0) { sendHelp(sender); return true; }

        switch (args[0].toLowerCase()) {
            case "reload":
                plugin.getConfigManager().reload();
                plugin.getMessagesManager().reload();
                plugin.getEffectsManager().reload();
                plugin.getAccountManager().reload();
                plugin.getLoginWorldManager().initialize();
                sender.sendMessage(plugin.getMessagesManager().get("plugin-reloaded"));
                break;

            case "menu":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(color("&cSadece oyuncular kullanabilir!"));
                    return true;
                }
                plugin.getKeylessGUI().openMainMenu((Player) sender);
                break;

            case "info":
                sender.sendMessage(color("&b====== &fKeyless Plugin &b======"));
                sender.sendMessage(color("&7Surum: &e2.0.0"));
                sender.sendMessage(color("&7Kayitli oyuncu: &e" + plugin.getAccountManager().getCount()));
                sender.sendMessage(color("&7Giris tipi: &e" + plugin.getConfigManager().getLoginType()));
                sender.sendMessage(color("&7LoginWorld: &e" + plugin.getConfigManager().getLoginWorldName()
                        + " &7(" + (plugin.getLoginWorldManager().getLoginWorld() != null ? "&aYuklendi" : "&cYuklenemedi") + "&7)"));
                sender.sendMessage(color("&7Premium: &e" + (plugin.getConfigManager().isPremiumEnabled() ? "&aAktif" : "&cDevre Disi")));
                sender.sendMessage(color("&7BCrypt cost: &e" + plugin.getConfigManager().getBcryptCost()));
                sender.sendMessage(color("&7Sunucu: &e" + org.bukkit.Bukkit.getServer().getName()
                        + " &7/ MC &e" + org.bukkit.Bukkit.getBukkitVersion()));
                sender.sendMessage(color("&b=========================="));
                break;

            default:
                sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(color("&b====== &fKeyless Komutlari &b======"));
        sender.sendMessage(color("&f/keyless reload &7- Yapilandirmayi yeniden yukle"));
        sender.sendMessage(color("&f/keyless menu &7- GUI yonetim panelini ac"));
        sender.sendMessage(color("&f/keyless info &7- Plugin bilgisi"));
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("keyless.admin")) return null;
        if (args.length == 1) return Arrays.asList("reload", "menu", "info");
        return null;
    }
}
