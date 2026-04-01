package dev.keyless.auth;

import at.favre.lib.crypto.bcrypt.BCrypt;
import dev.keyless.KeylessPlugin;
import dev.keyless.models.Account;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.UUID;

public class AccountManager {

    private final KeylessPlugin plugin;
    private FileConfiguration data;
    private File dataFile;

    public AccountManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        dataFile = new File(plugin.getDataFolder(), "accounts.yml");
        if (!dataFile.exists()) plugin.saveResource("accounts.yml", false);
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void reload() {
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    // ---- Temel işlemler ----
    public boolean isRegistered(String name) {
        return data.contains("accounts." + name.toLowerCase());
    }

    public Account getAccount(String name) {
        String path = "accounts." + name.toLowerCase();
        if (!data.contains(path)) return null;

        Account acc = new Account();
        acc.setPlayerName(data.getString(path + ".name", name));
        acc.setUuid(data.getString(path + ".uuid", ""));
        acc.setHashedPassword(data.getString(path + ".password", ""));
        acc.setEmail(data.getString(path + ".email", ""));
        try {
            acc.setType(Account.AccountType.valueOf(data.getString(path + ".type", "CRACKED")));
        } catch (IllegalArgumentException e) {
            acc.setType(Account.AccountType.CRACKED);
        }
        acc.setLocked(data.getBoolean(path + ".locked", false));
        acc.setRegisteredAt(data.getLong(path + ".registered-at", System.currentTimeMillis()));
        acc.setLastLogin(data.getLong(path + ".last-login", -1));
        acc.setLastIp(data.getString(path + ".last-ip", ""));
        return acc;
    }

    public void saveAccount(Account acc) {
        String path = "accounts." + acc.getPlayerName().toLowerCase();
        data.set(path + ".name",          acc.getPlayerName());
        data.set(path + ".uuid",          acc.getUuid());
        data.set(path + ".password",      acc.getHashedPassword());
        data.set(path + ".email",         acc.getEmail());
        data.set(path + ".type",          acc.getType().name());
        data.set(path + ".locked",        acc.isLocked());
        data.set(path + ".registered-at", acc.getRegisteredAt());
        data.set(path + ".last-login",    acc.getLastLogin());
        data.set(path + ".last-ip",       acc.getLastIp());
        save();
    }

    public void deleteAccount(String name) {
        data.set("accounts." + name.toLowerCase(), null);
        save();
    }

    // ---- Kayıt ----
    public Account register(String name, UUID uuid, String password, String email, String ip) {
        int cost   = plugin.getConfigManager().getBcryptCost();
        String hash = BCrypt.withDefaults().hashToString(cost, password.toCharArray());

        Account acc = new Account(name, uuid.toString(), hash, email, Account.AccountType.CRACKED);
        acc.setLastIp(ip);
        acc.setLastLogin(System.currentTimeMillis());
        saveAccount(acc);
        return acc;
    }

    public Account registerPremium(String name, UUID uuid, String ip) {
        Account acc = new Account(name, uuid.toString(), "", "", Account.AccountType.PREMIUM);
        acc.setLocked(plugin.getConfigManager().isLockPremiumAccounts());
        acc.setLastIp(ip);
        acc.setLastLogin(System.currentTimeMillis());
        saveAccount(acc);
        return acc;
    }

    // ---- Doğrulama ----
    public boolean checkPassword(Account acc, String raw) {
        if (acc == null || acc.getHashedPassword() == null || acc.getHashedPassword().isEmpty()) return false;
        BCrypt.Result result = BCrypt.verifyer().verify(raw.toCharArray(), acc.getHashedPassword());
        return result.verified;
    }

    // ---- Güncelleme ----
    public void updatePassword(String name, String newPass) {
        Account acc = getAccount(name);
        if (acc == null) return;
        int cost  = plugin.getConfigManager().getBcryptCost();
        String hash = BCrypt.withDefaults().hashToString(cost, newPass.toCharArray());
        acc.setHashedPassword(hash);
        saveAccount(acc);
    }

    public void updateLastLogin(Account acc, String ip) {
        acc.setLastLogin(System.currentTimeMillis());
        acc.setLastIp(ip);
        saveAccount(acc);
    }

    // ---- İstatistik ----
    public int getCount() {
        org.bukkit.configuration.ConfigurationSection section = data.getConfigurationSection("accounts");
        return section == null ? 0 : section.getKeys(false).size();
    }

    private void save() {
        try { data.save(dataFile); }
        catch (Exception e) { plugin.getLogger().severe("accounts.yml kaydedilemedi: " + e.getMessage()); }
    }
}
