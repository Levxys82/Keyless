package dev.keyless.managers;

import dev.keyless.KeylessPlugin;
import dev.keyless.compat.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Tüm görsel efektleri (Title/BossBar/ActionBar/Scoreboard) koordine eder.
 * TAB plugin entegrasyonu reflection ile yapılmıştır (tüm versiyonlarla uyumlu).
 */
public class EffectManager {

    private final KeylessPlugin plugin;
    private final Map<UUID, BukkitTask> actionBarTasks = new HashMap<>();

    public EffectManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    // ================================================================
    //   TITLE
    // ================================================================
    public void sendTitle(Player player, String type) {
        if (!plugin.getEffectsManager().isTitleEnabled(type)) return;
        TitleHelper.send(player,
                plugin.getEffectsManager().getTitleText(type),
                plugin.getEffectsManager().getSubtitleText(type),
                plugin.getEffectsManager().getTitleFadeIn(type),
                plugin.getEffectsManager().getTitleStay(type),
                plugin.getEffectsManager().getTitleFadeOut(type));
    }

    public void sendTitle(Player player, String type, String... replacements) {
        if (!plugin.getEffectsManager().isTitleEnabled(type)) return;
        String title    = plugin.getEffectsManager().getTitleText(type);
        String subtitle = plugin.getEffectsManager().getSubtitleText(type);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            title    = title.replace(replacements[i], replacements[i + 1]);
            subtitle = subtitle.replace(replacements[i], replacements[i + 1]);
        }
        TitleHelper.send(player, title, subtitle,
                plugin.getEffectsManager().getTitleFadeIn(type),
                plugin.getEffectsManager().getTitleStay(type),
                plugin.getEffectsManager().getTitleFadeOut(type));
    }

    // ================================================================
    //   BOSSBAR
    // ================================================================
    public void showBossBar(Player player, int totalSeconds) {
        if (!plugin.getEffectsManager().isBossBarEnabled()) return;
        String text = plugin.getEffectsManager().getBossBarText()
                .replace("{time}", String.valueOf(totalSeconds));
        text = plugin.getEffectsManager().color(text);
        BossBarHelper.show(player, text,
                plugin.getEffectsManager().getBossBarColor(),
                plugin.getEffectsManager().getBossBarStyle());
    }

    public void updateBossBar(Player player, int remaining, int total) {
        String text = plugin.getEffectsManager().getBossBarText()
                .replace("{time}", String.valueOf(remaining));
        text = plugin.getEffectsManager().color(text);
        double progress = total > 0 ? (double) remaining / total : 0.0;
        BossBarHelper.update(player, text, progress);
    }

    public void hideBossBar(Player player) {
        BossBarHelper.hide(player);
    }

    // ================================================================
    //   ACTIONBAR
    // ================================================================
    public void startActionBar(Player player, boolean registering) {
        if (!plugin.getEffectsManager().isActionBarEnabled()) return;
        stopActionBar(player);
        String msg = registering
                ? plugin.getEffectsManager().getActionBarRegister()
                : plugin.getEffectsManager().getActionBarLogin();

        BukkitTask task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) { stopActionBar(player); return; }
            ActionBarHelper.send(player, msg);
        }, 0L, 20L);
        actionBarTasks.put(player.getUniqueId(), task);
    }

    public void updateActionBarTimer(Player player, int remaining) {
        if (!plugin.getEffectsManager().isActionBarEnabled()) return;
        String text = plugin.getEffectsManager().getActionBarTimer()
                .replace("{time}", String.valueOf(remaining));
        text = plugin.getEffectsManager().color(text);
        ActionBarHelper.send(player, text);
    }

    public void stopActionBar(Player player) {
        BukkitTask t = actionBarTasks.remove(player.getUniqueId());
        if (t != null) t.cancel();
    }

    // ================================================================
    //   SCOREBOARD
    // ================================================================
    public void showScoreboard(Player player, boolean registering, int remainingSeconds) {
        if (!plugin.getEffectsManager().isScoreboardEnabled()) return;
        String type = registering ? "register" : "login";
        List<String> lines = plugin.getEffectsManager().getScoreboardLines(type);
        String serverName = plugin.getConfigManager().getServerName();
        for (int i = 0; i < lines.size(); i++) {
            lines.set(i, lines.get(i)
                    .replace("{player}", player.getName())
                    .replace("{server}", serverName)
                    .replace("{time}", String.valueOf(remainingSeconds)));
        }
        ScoreboardHelper.show(player, plugin.getEffectsManager().getScoreboardTitle(), lines);
    }

    public void hideScoreboard(Player player) {
        ScoreboardHelper.remove(player);
    }

    // ================================================================
    //   TÜMÜNÜ TEMİZLE
    // ================================================================
    public void clearAll(Player player) {
        TitleHelper.clear(player);
        hideBossBar(player);
        stopActionBar(player);
        hideScoreboard(player);
    }

    // ================================================================
    //   TAB ENTEGRASYonu (Reflection — tüm TAB versiyonlarıyla uyumlu)
    // ================================================================

    /**
     * Oyuncu giriş ekranındayken TAB'ın tüm efektlerini devre dışı bırakır.
     * TAB kurulu değilse sessizce geçer.
     */
    public void disableTab(Player player) {
        try {
            Class<?> tabApiClass = Class.forName("me.neznamy.tab.api.TabAPI");
            Object tabApi = tabApiClass.getMethod("getInstance").invoke(null);
            if (tabApi == null) return;

            Object tabPlayer = tabApiClass.getMethod("getPlayer", UUID.class)
                    .invoke(tabApi, player.getUniqueId());
            if (tabPlayer == null) return;

            // Scoreboard kapat
            try {
                Object sbManager = tabApiClass.getMethod("getScoreboardManager").invoke(tabApi);
                if (sbManager != null) {
                    sbManager.getClass()
                            .getMethod("resetScoreboard", tabPlayer.getClass())
                            .invoke(sbManager, tabPlayer);
                }
            } catch (Exception ignored) {}

            // Nametag gizle
            try {
                Object nametagManager = tabApiClass.getMethod("getNameTagManager").invoke(tabApi);
                if (nametagManager != null) {
                    nametagManager.getClass()
                            .getMethod("hideNameTag", tabPlayer.getClass())
                            .invoke(nametagManager, tabPlayer);
                }
            } catch (Exception ignored) {}

        } catch (Exception ignored) {}
    }

    /**
     * Oyuncu giriş yaptıktan sonra TAB'ın efektlerini geri açar.
     * TAB kurulu değilse sessizce geçer.
     */
    public void enableTab(Player player) {
        try {
            Class<?> tabApiClass = Class.forName("me.neznamy.tab.api.TabAPI");
            Object tabApi = tabApiClass.getMethod("getInstance").invoke(null);
            if (tabApi == null) return;

            Object tabPlayer = tabApiClass.getMethod("getPlayer", UUID.class)
                    .invoke(tabApi, player.getUniqueId());
            if (tabPlayer == null) return;

            // Scoreboard aç
            try {
                Object sbManager = tabApiClass.getMethod("getScoreboardManager").invoke(tabApi);
                if (sbManager != null) {
                    sbManager.getClass()
                            .getMethod("resetScoreboard", tabPlayer.getClass())
                            .invoke(sbManager, tabPlayer);
                }
            } catch (Exception ignored) {}

            // Nametag göster
            try {
                Object nametagManager = tabApiClass.getMethod("getNameTagManager").invoke(tabApi);
                if (nametagManager != null) {
                    nametagManager.getClass()
                            .getMethod("showNameTag", tabPlayer.getClass())
                            .invoke(nametagManager, tabPlayer);
                }
            } catch (Exception ignored) {}

        } catch (Exception ignored) {}
    }
}