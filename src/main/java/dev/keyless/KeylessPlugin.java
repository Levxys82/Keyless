package dev.keyless;

import dev.keyless.auth.AccountManager;
import dev.keyless.auth.AuthHandler;
import dev.keyless.auth.SessionManager;
import dev.keyless.commands.KeylessAdminCommand;
import dev.keyless.commands.KeylessCommand;
import dev.keyless.config.ConfigManager;
import dev.keyless.config.EffectsManager;
import dev.keyless.config.MessagesManager;
import dev.keyless.gui.KeylessGUI;
import dev.keyless.listeners.ChatListener;
import dev.keyless.listeners.GUIListener;
import dev.keyless.listeners.PlayerJoinListener;
import dev.keyless.listeners.ProtectionListener;
import dev.keyless.managers.EffectManager;
import dev.keyless.managers.LoginWorldManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Keyless v2.0.0 — Evrensel Chat Auth Plugin
 * Bukkit / Spigot / Paper / Purpur | 1.8 - 1.21+
 * Java 8 hedefli — tüm platformlarda çalışır.
 */
public class KeylessPlugin extends JavaPlugin {

    private ConfigManager    configManager;
    private MessagesManager  messagesManager;
    private EffectsManager   effectsManager;

    private AccountManager   accountManager;
    private SessionManager   sessionManager;

    private EffectManager    effectManager;
    private LoginWorldManager loginWorldManager;
    private AuthHandler      authHandler;
    private KeylessGUI       keylessGUI;

    @Override
    public void onEnable() {
        getLogger().info("====================================");
        getLogger().info("  Keyless v2.0.0 yukleniyor...");
        getLogger().info("  Platform: " + getServerName());
        getLogger().info("  Bukkit API: " + Bukkit.getBukkitVersion());
        getLogger().info("====================================");

        // ---- Konfigürasyon ----
        configManager   = new ConfigManager(this);
        messagesManager = new MessagesManager(this);
        effectsManager  = new EffectsManager(this);

        configManager.load();
        messagesManager.load();
        effectsManager.load();

        // ---- Veri ----
        accountManager = new AccountManager(this);
        sessionManager = new SessionManager();
        accountManager.load();

        // ---- Yöneticiler ----
        effectManager     = new EffectManager(this);
        loginWorldManager = new LoginWorldManager(this);
        authHandler       = new AuthHandler(this);
        keylessGUI        = new KeylessGUI(this);

        // ---- LoginWorld ----
        loginWorldManager.initialize();

        // ---- BungeeCord kanalı ----
        try {
            getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        } catch (Exception ignored) {}

        // ---- Listener'lar ----
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);

        // ---- Komutlar ----
        getCommand("keyless").setExecutor(new KeylessCommand(this));
        getCommand("keylessadmin").setExecutor(new KeylessAdminCommand(this));
        getCommand("keyless").setTabCompleter(new KeylessCommand(this));
        getCommand("keylessadmin").setTabCompleter(new KeylessAdminCommand(this));

        getLogger().info("Keyless basariyla yuklendi! " + accountManager.getCount() + " kayitli oyuncu.");
    }

    @Override
    public void onDisable() {
        // Tüm oturumları temizle
        if (sessionManager != null) sessionManager.clearAll();
        dev.keyless.compat.BossBarHelper.hideAll();
        dev.keyless.compat.ScoreboardHelper.removeAll();
        getLogger().info("Keyless devre disi birakildi.");
    }

    // ---- Getterlar ----
    public ConfigManager      getConfigManager()     { return configManager; }
    public MessagesManager    getMessagesManager()   { return messagesManager; }
    public EffectsManager     getEffectsManager()    { return effectsManager; }
    public AccountManager     getAccountManager()    { return accountManager; }
    public SessionManager     getSessionManager()    { return sessionManager; }
    public EffectManager      getEffectManager()     { return effectManager; }
    public LoginWorldManager  getLoginWorldManager() { return loginWorldManager; }
    public AuthHandler        getAuthHandler()       { return authHandler; }
    public KeylessGUI         getKeylessGUI()        { return keylessGUI; }

    // ---- Yardımcı ----
    private String getServerName() {
        try { return Bukkit.getServer().getName(); }
        catch (Exception e) { return "Unknown"; }
    }
}
