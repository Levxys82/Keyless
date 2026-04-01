package dev.keyless.config;

import dev.keyless.KeylessPlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class MessagesManager {

    private final KeylessPlugin plugin;
    private FileConfiguration cfg;
    private File file;

    public MessagesManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    /** Prefix + mesaj, renk uygulanmış. */
    public String get(String key) {
        String prefix = color(cfg.getString("prefix", "&8[&bKeyless&8] &r"));
        String msg    = cfg.getString(key, "&cMesaj bulunamadi: " + key);
        return color(prefix + msg);
    }

    /** Prefix olmadan mesaj, renk uygulanmış. */
    public String getRaw(String key) {
        return color(cfg.getString(key, "&cMesaj bulunamadi: " + key));
    }

    /** Prefix + mesaj + yer tutucular. */
    public String get(String key, String... pairs) {
        String msg = get(key);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            msg = msg.replace(pairs[i], pairs[i + 1]);
        }
        return msg;
    }

    /** Prefix olmadan, yer tutucularla. */
    public String getRaw(String key, String... pairs) {
        String msg = getRaw(key);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            msg = msg.replace(pairs[i], pairs[i + 1]);
        }
        return msg;
    }

    public String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public FileConfiguration getCfg() { return cfg; }
}
