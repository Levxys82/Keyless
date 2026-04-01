package dev.keyless.config;

import dev.keyless.KeylessPlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final KeylessPlugin plugin;
    private FileConfiguration cfg;

    public ConfigManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.cfg = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.cfg = plugin.getConfig();
    }

    public FileConfiguration getCfg() { return cfg; }

    // ---- Giriş modu ----
    public String getLoginType()        { return cfg.getString("login-type", "WORLD").toUpperCase(); }
    public String getLoginWorld()       { return cfg.getString("world", "lobby"); }
    public String getLoginServer()      { return cfg.getString("server-name", "lobby"); }
    public boolean isLoginDisabled()    {return getLoginType().equals("DISABLED");
    }

    // ---- LoginWorld ----
    public String getLoginWorldName()   { return cfg.getString("login-world.name", "LoginWorld"); }
    public boolean isMakeInvisible()    { return cfg.getBoolean("login-world.make-invisible", true); }
    public double getSpawnX()           { return cfg.getDouble("login-world.spawn.x", 0.5); }
    public double getSpawnY()           { return cfg.getDouble("login-world.spawn.y", 64.0); }
    public double getSpawnZ()           { return cfg.getDouble("login-world.spawn.z", 0.5); }
    public float  getSpawnYaw()         { return (float) cfg.getDouble("login-world.spawn.yaw", 0); }
    public float  getSpawnPitch()       { return (float) cfg.getDouble("login-world.spawn.pitch", 0); }

    // ---- Koruma ----
    public boolean isAllowMovement()    { return cfg.getBoolean("protection.allow-movement", false); }
    public boolean isAllowLookAround()  { return cfg.getBoolean("protection.allow-look-around", false); }

    public List<String> getAllowedCommands() {
        List<String> raw = cfg.getStringList("protection.allowed-commands");
        List<String> lower = new ArrayList<>();
        for (String cmd : raw) lower.add(cmd.toLowerCase().trim());
        return lower;
    }

    /** Eski uyumluluk — freeze = hareket engeli demek */
    public boolean isFreezePlayer()     { return !isAllowMovement(); }

    // ---- Güvenlik ----
    public int    getMaxAttempts()      { return cfg.getInt("security.max-attempts", 5); }
    public int    getLoginTimeout()     { return cfg.getInt("security.login-timeout", 60); }
    public boolean isKickOnMax()        { return cfg.getBoolean("security.kick-on-max-attempts", true); }
    public int    getMinPassLen()       { return cfg.getInt("security.min-password-length", 6); }
    public int    getMaxPassLen()       { return cfg.getInt("security.max-password-length", 32); }
    public int    getBcryptCost()       { return cfg.getInt("security.bcrypt-cost", 10); }

    // ---- Premium ----
    public boolean isPremiumEnabled()           { return cfg.getBoolean("premium.enabled", true); }
    public boolean isLockPremiumAccounts()      { return cfg.getBoolean("premium.lock-premium-accounts", true); }
    public boolean isPremiumOnlineOnly()        { return cfg.getBoolean("premium.only-in-online-mode", true); }
    public boolean isFloodgateAutoLogin()       { return cfg.getBoolean("premium.floodgate-auto-login", false); }

    // ---- E-posta ----
    public boolean isEmailRequested()           { return cfg.getBoolean("email.request-on-register", false); }
    public boolean isEmailRequired()            { return cfg.getBoolean("email.required", false); }

    // ---- Sunucu ----
    public String getServerName()       { return cfg.getString("server.name", "MyServer"); }
    public String getDiscordLink()      { return cfg.getString("server.discord", "https://discord.gg/yourserver"); }
    public String getEmailLink()        { return cfg.getString("server.email", "admin@yourserver.net"); }

    // ---- Ses ----
    public boolean isSoundEnabled(String key)    { return cfg.getBoolean("sounds." + key + ".enabled", true); }
    public String getSoundName(String key)        { return cfg.getString("sounds." + key + ".sound", "ENTITY_PLAYER_LEVELUP"); }
    public String getSoundNameLegacy(String key)  { return cfg.getString("sounds." + key + ".sound-legacy", "LEVEL_UP"); }
    public float  getSoundVolume(String key)      { return (float) cfg.getDouble("sounds." + key + ".volume", 1.0); }
    public float  getSoundPitch(String key)       { return (float) cfg.getDouble("sounds." + key + ".pitch", 1.0); }

    public String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
