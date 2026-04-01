package dev.keyless.compat;

import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Ses çalma — 1.8 (legacy) ve 1.9+ (yeni isim) uyumlu.
 */
public final class SoundHelper {

    /**
     * Önce modern ismi dener, bulamazsa legacy ismi dener.
     */
    public static void play(Player player, String soundName, String soundNameLegacy,
                             float volume, float pitch) {
        if (player == null || !player.isOnline()) return;

        Sound sound = resolveSound(soundName);
        if (sound == null) sound = resolveSound(soundNameLegacy);
        if (sound == null) return;

        try {
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (Exception ignored) {}
    }

    private static Sound resolveSound(String name) {
        if (name == null || name.isEmpty()) return null;
        try {
            return Sound.valueOf(name.toUpperCase().replace(".", "_").replace(":", "_"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
