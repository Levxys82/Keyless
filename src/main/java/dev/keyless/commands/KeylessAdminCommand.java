package dev.keyless.commands;

import dev.keyless.KeylessPlugin;
import dev.keyless.models.Account;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class KeylessAdminCommand implements CommandExecutor, TabCompleter {

    private final KeylessPlugin plugin;
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");

    public KeylessAdminCommand(KeylessPlugin plugin) {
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

            case "unregister": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin unregister <oyuncu>")); return true; }
                String target = args[1];
                if (!plugin.getAccountManager().isRegistered(target)) {
                    sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", target));
                    return true;
                }
                plugin.getAccountManager().deleteAccount(target);
                Player online = Bukkit.getPlayer(target);
                if (online != null) plugin.getSessionManager().logout(online.getUniqueId());
                sender.sendMessage(plugin.getMessagesManager().get("admin-player-unregistered", "{player}", target));
                break;
            }

            case "forcelogin": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin forcelogin <oyuncu>")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(plugin.getMessagesManager().get("player-not-found", "{player}", args[1]));
                    return true;
                }
                plugin.getAuthHandler().cancelTasks(target.getUniqueId());
                plugin.getEffectManager().clearAll(target);
                plugin.getSessionManager().setLoggedIn(target.getUniqueId());
                plugin.getAuthHandler().sendToLobby(target);
                sender.sendMessage(plugin.getMessagesManager().get("admin-force-login", "{player}", target.getName()));
                target.sendMessage(plugin.getMessagesManager().get("admin-force-login-notify"));
                break;
            }

            case "setpassword": {
                if (args.length < 3) { sender.sendMessage(color("&cKullanim: /keylessadmin setpassword <oyuncu> <yenisifre>")); return true; }
                if (!plugin.getAccountManager().isRegistered(args[1])) {
                    sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1]));
                    return true;
                }
                plugin.getAccountManager().updatePassword(args[1], args[2]);
                sender.sendMessage(plugin.getMessagesManager().get("admin-password-changed", "{player}", args[1]));
                break;
            }

            case "info": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin info <oyuncu>")); return true; }
                Account acc = plugin.getAccountManager().getAccount(args[1]);
                if (acc == null) {
                    sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1]));
                    return true;
                }
                Player online = Bukkit.getPlayer(args[1]);
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-header", "{player}", acc.getPlayerName()));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-uuid",     "{uuid}",  acc.getUuid()));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-type",     "{type}",  acc.getType().name()));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-locked",   "{locked}", acc.isLocked() ? color("&cEvet") : color("&aHayir")));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-email",    "{email}", acc.getEmail().isEmpty() ? "(yok)" : acc.getEmail()));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-ip",       "{ip}",    acc.getLastIp()));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-registered", "{date}", acc.getRegisteredAt() > 0 ? SDF.format(new Date(acc.getRegisteredAt())) : "Bilinmiyor"));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-last-login", "{date}", acc.getLastLogin() > 0 ? SDF.format(new Date(acc.getLastLogin())) : "Hic giris yapilmamis"));
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-online",   "{status}", online != null ? color("&aEvet") : color("&cHayir")));
                if (online != null) {
                    boolean loggedIn = plugin.getSessionManager().isLoggedIn(online.getUniqueId());
                    sender.sendMessage(plugin.getMessagesManager().get("admin-info-auth-status", "{status}", loggedIn ? color("&aGiris Yapilmis") : color("&eBeklemede")));
                }
                sender.sendMessage(plugin.getMessagesManager().get("admin-info-footer"));
                break;
            }

            case "lock": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin lock <oyuncu>")); return true; }
                Account acc = plugin.getAccountManager().getAccount(args[1]);
                if (acc == null) { sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1])); return true; }
                acc.setLocked(true);
                plugin.getAccountManager().saveAccount(acc);
                sender.sendMessage(plugin.getMessagesManager().get("admin-account-locked", "{player}", args[1]));
                break;
            }

            case "unlock": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin unlock <oyuncu>")); return true; }
                Account acc = plugin.getAccountManager().getAccount(args[1]);
                if (acc == null) { sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1])); return true; }
                acc.setLocked(false);
                plugin.getAccountManager().saveAccount(acc);
                sender.sendMessage(plugin.getMessagesManager().get("admin-account-unlocked", "{player}", args[1]));
                break;
            }

            case "setpremium": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin setpremium <oyuncu>")); return true; }
                Account acc = plugin.getAccountManager().getAccount(args[1]);
                if (acc == null) { sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1])); return true; }
                acc.setType(Account.AccountType.PREMIUM);
                acc.setLocked(plugin.getConfigManager().isLockPremiumAccounts());
                plugin.getAccountManager().saveAccount(acc);
                sender.sendMessage(plugin.getMessagesManager().get("admin-set-premium", "{player}", args[1]));
                break;
            }

            case "setcracked": {
                if (args.length < 2) { sender.sendMessage(color("&cKullanim: /keylessadmin setcracked <oyuncu>")); return true; }
                Account acc = plugin.getAccountManager().getAccount(args[1]);
                if (acc == null) { sender.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered", "{player}", args[1])); return true; }
                acc.setType(Account.AccountType.CRACKED);
                acc.setLocked(false);
                plugin.getAccountManager().saveAccount(acc);
                sender.sendMessage(plugin.getMessagesManager().get("admin-set-cracked", "{player}", args[1]));
                break;
            }

            default: sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(color("&b====== &fKeylessAdmin Komutlari &b======"));
        sender.sendMessage(color("&f/keylessadmin unregister <oyuncu> &7- Kaydi sil"));
        sender.sendMessage(color("&f/keylessadmin forcelogin <oyuncu> &7- Zorla giris yaptir"));
        sender.sendMessage(color("&f/keylessadmin setpassword <oyuncu> <sifre> &7- Sifre degistir"));
        sender.sendMessage(color("&f/keylessadmin info <oyuncu> &7- Hesap bilgisi"));
        sender.sendMessage(color("&f/keylessadmin lock <oyuncu> &7- Hesabi kilitle"));
        sender.sendMessage(color("&f/keylessadmin unlock <oyuncu> &7- Kilidi kaldir"));
        sender.sendMessage(color("&f/keylessadmin setpremium <oyuncu> &7- Premium yap"));
        sender.sendMessage(color("&f/keylessadmin setcracked <oyuncu> &7- Cracked yap"));
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("keyless.admin")) return null;
        if (args.length == 1)
            return Arrays.asList("unregister","forcelogin","setpassword","info","lock","unlock","setpremium","setcracked");
        if (args.length == 2)
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        return null;
    }
}
