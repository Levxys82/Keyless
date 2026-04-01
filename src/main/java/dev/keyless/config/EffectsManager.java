package dev.keyless.config;

import dev.keyless.KeylessPlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class EffectsManager {

    private final KeylessPlugin plugin;
    private FileConfiguration cfg;
    private File file;

    public EffectsManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "effects.yml");
        if (!file.exists()) plugin.saveResource("effects.yml", false);
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    // ---- Title ----
    public boolean isTitleEnabled(String type)   { return cfg.getBoolean("title." + type + ".enabled", true); }
    public String  getTitleText(String type)      { return color(cfg.getString("title." + type + ".title", "")); }
    public String  getSubtitleText(String type)   { return color(cfg.getString("title." + type + ".subtitle", "")); }
    public int     getTitleFadeIn(String type)    { return cfg.getInt("title." + type + ".fade-in", 10); }
    public int     getTitleStay(String type)      { return cfg.getInt("title." + type + ".stay", 9999); }
    public int     getTitleFadeOut(String type)   { return cfg.getInt("title." + type + ".fade-out", 10); }

    // ---- BossBar ----
    public boolean isBossBarEnabled()   { return cfg.getBoolean("bossbar.enabled", true); }
    public String  getBossBarText()     { return cfg.getString("bossbar.text", "&b⏱ &7Kalan: &e{time}s"); }
    public String  getBossBarColor()    { return cfg.getString("bossbar.color", "BLUE").toUpperCase(); }
    public String  getBossBarStyle()    { return cfg.getString("bossbar.style", "SOLID").toUpperCase(); }

    // ---- ActionBar ----
    public boolean isActionBarEnabled()         { return cfg.getBoolean("actionbar.enabled", true); }
    public String  getActionBarLogin()          { return color(cfg.getString("actionbar.login-waiting", "&e⚡ Sifrenizi yazin! &e⚡")); }
    public String  getActionBarRegister()       { return color(cfg.getString("actionbar.register-waiting", "&a✎ Yeni sifre belirleyin! &a✎")); }
    public String  getActionBarTimer()          { return cfg.getString("actionbar.timer-text", "&7Kalan: &e{time}s"); }

    // ---- Scoreboard ----
    public boolean isScoreboardEnabled()        { return cfg.getBoolean("scoreboard.enabled", false); }
    public String  getScoreboardTitle()         { return color(cfg.getString("scoreboard.title", "&b&lKeyless Auth")); }
    public List<String> getScoreboardLines(String type) {
        List<String> raw = cfg.getStringList("scoreboard.lines-" + type);
        List<String> result = new ArrayList<>();
        for (String line : raw) result.add(color(line));
        return result;
    }

    public String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public FileConfiguration getCfg() { return cfg; }
}
