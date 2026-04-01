package dev.keyless.compat;

import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * BossBar yönetimi — tam reflection tabanlı.
 * 1.9+ sunucularda aktif, 1.8'de sessizce devre dışı kalır.
 * Derleme sırasında BossBar sınıflarına bağımlılık yoktur.
 */
public final class BossBarHelper {

    private static final boolean SUPPORTED;
    private static final Map<UUID, Object> bossBars = new HashMap<>();

    // Reflection metodları
    private static Method createBossBar;
    private static Method bossBarSetTitle;
    private static Method bossBarSetProgress;
    private static Method bossBarAddPlayer;
    private static Method bossBarRemovePlayer;
    private static Method bossBarRemoveAll;

    static {
        boolean ok = false;
        if (VersionHelper.is1_9Plus()) {
            try {
                Class<?> bukkit   = Class.forName("org.bukkit.Bukkit");
                Class<?> barColor = Class.forName("org.bukkit.boss.BarColor");
                Class<?> barStyle = Class.forName("org.bukkit.boss.BarStyle");
                Class<?> bossBar  = Class.forName("org.bukkit.boss.BossBar");

                createBossBar = bukkit.getMethod("createBossBar",
                        String.class, barColor, barStyle);
                bossBarSetTitle    = bossBar.getMethod("setTitle", String.class);
                bossBarSetProgress = bossBar.getMethod("setProgress", double.class);
                bossBarAddPlayer   = bossBar.getMethod("addPlayer",
                        Class.forName("org.bukkit.entity.Player"));
                bossBarRemovePlayer = bossBar.getMethod("removePlayer",
                        Class.forName("org.bukkit.entity.Player"));
                bossBarRemoveAll   = bossBar.getMethod("removeAll");
                ok = true;
            } catch (Exception ignored) {}
        }
        SUPPORTED = ok;
    }

    public static void show(Player player, String text, String colorName, String styleName) {
        if (!SUPPORTED || player == null) return;
        hide(player);
        try {
            Class<?> barColor = Class.forName("org.bukkit.boss.BarColor");
            Class<?> barStyle = Class.forName("org.bukkit.boss.BarStyle");

            Object color;
            try { color = Enum.valueOf((Class<Enum>) barColor, colorName); }
            catch (Exception e) { color = barColor.getEnumConstants()[0]; }

            Object style;
            try { style = Enum.valueOf((Class<Enum>) barStyle, styleName); }
            catch (Exception e) { style = barStyle.getEnumConstants()[0]; }

            Object bar = createBossBar.invoke(null, text, color, style);
            bossBarSetProgress.invoke(bar, 1.0);
            bossBarAddPlayer.invoke(bar, player);
            bossBars.put(player.getUniqueId(), bar);
        } catch (Exception ignored) {}
    }

    public static void update(Player player, String text, double progress) {
        if (!SUPPORTED) return;
        Object bar = bossBars.get(player.getUniqueId());
        if (bar == null) return;
        try {
            bossBarSetTitle.invoke(bar, text);
            bossBarSetProgress.invoke(bar, Math.max(0.0, Math.min(1.0, progress)));
        } catch (Exception ignored) {}
    }

    public static void hide(Player player) {
        if (!SUPPORTED || player == null) return;
        Object bar = bossBars.remove(player.getUniqueId());
        if (bar == null) return;
        try { bossBarRemovePlayer.invoke(bar, player); } catch (Exception ignored) {}
    }

    public static void hideAll() {
        if (!SUPPORTED) return;
        for (Object bar : bossBars.values()) {
            try { bossBarRemoveAll.invoke(bar); } catch (Exception ignored) {}
        }
        bossBars.clear();
    }

    public static boolean isSupported() { return SUPPORTED; }
}
