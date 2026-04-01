package dev.keyless.compat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Scoreboard yönetimi — 1.8+ uyumlu.
 * registerNewObjective API farkını reflection ile çözer.
 */
public final class ScoreboardHelper {

    private static final Map<UUID, Scoreboard> scoreboards = new HashMap<>();

    private static final String[] UNIQUE_CODES = {
        "\u00a70\u00a7r", "\u00a71\u00a7r", "\u00a72\u00a7r", "\u00a73\u00a7r",
        "\u00a74\u00a7r", "\u00a75\u00a7r", "\u00a76\u00a7r", "\u00a77\u00a7r",
        "\u00a78\u00a7r", "\u00a79\u00a7r", "\u00a7a\u00a7r", "\u00a7b\u00a7r",
        "\u00a7c\u00a7r", "\u00a7d\u00a7r", "\u00a7e\u00a7r", "\u00a7f\u00a7r",
    };

    public static void show(Player player, String title, List<String> lines) {
        try {
            Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

            // 1.8: registerNewObjective(name, criteria)
            // 1.13+: registerNewObjective(name, criteria, displayName)
            Objective obj = createObjective(board, "keyless_auth", "dummy", title);
            obj.setDisplaySlot(DisplaySlot.SIDEBAR);

            int score = lines.size();
            for (int i = 0; i < lines.size() && i < UNIQUE_CODES.length; i++) {
                String line     = lines.get(i);
                String teamName = "kl_" + i;
                String entry    = UNIQUE_CODES[i];

                Team team = board.registerNewTeam(teamName);
                team.addEntry(entry);
                applyLineToTeam(team, line);
                obj.getScore(entry).setScore(score--);
            }

            player.setScoreboard(board);
            scoreboards.put(player.getUniqueId(), board);
        } catch (Exception ignored) {}
    }

    /** 1.8 uyumlu prefix/suffix satır bölümü (maks 16 char) */
    @SuppressWarnings("deprecation")
    private static void applyLineToTeam(Team team, String line) {
        if (line.length() <= 16) {
            team.setPrefix(line);
            team.setSuffix("");
        } else {
            String prefix = line.substring(0, 16);
            String lastColor = ChatColor.getLastColors(prefix);
            String suffix = lastColor + line.substring(16, Math.min(line.length(), 16 + 16 - lastColor.length()));
            team.setPrefix(prefix);
            team.setSuffix(suffix);
        }
    }

    /** 1.8 (2 arg) ve 1.13+ (3 arg) uyumlu objective oluşturma — reflection kullanır */
    @SuppressWarnings("deprecation")
    private static Objective createObjective(Scoreboard board, String name, String criteria, String displayName) {
        // Önce 3-argüman versiyonunu reflection ile dene (1.13+)
        try {
            Method m = board.getClass().getMethod("registerNewObjective",
                    String.class, String.class, String.class);
            return (Objective) m.invoke(board, name, criteria, displayName);
        } catch (Exception e) {
            // 1.8 API (2 argüman)
            try {
                Objective obj = board.registerNewObjective(name, criteria);
                try { obj.setDisplayName(displayName); } catch (Exception ignored) {}
                return obj;
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public static void remove(Player player) {
        try {
            scoreboards.remove(player.getUniqueId());
            if (Bukkit.getScoreboardManager() != null) {
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            }
        } catch (Exception ignored) {}
    }

    public static void removeAll() {
        scoreboards.clear();
    }
}
