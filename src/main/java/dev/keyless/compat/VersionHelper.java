package dev.keyless.compat;

import org.bukkit.Bukkit;

/**
 * Sunucu sürümünü tespit eder.
 * Tüm platformlarda (Bukkit/Spigot/Paper/Purpur) çalışır.
 */
public final class VersionHelper {

    private static final int MINOR;   // 8, 9, 10 ... 21
    private static final int PATCH;   // ikinci alt sürüm (1.8.8 → 8)

    static {
        String version = Bukkit.getBukkitVersion(); // örn: "1.21.4-R0.1-SNAPSHOT"
        String[] parts = version.split("[-.]");
        int minor = 8;
        int patch = 0;
        try {
            if (parts.length >= 2) minor = Integer.parseInt(parts[1]);
            if (parts.length >= 3) patch = Integer.parseInt(parts[2]);
        } catch (NumberFormatException ignored) {}
        MINOR = minor;
        PATCH = patch;
    }

    public static int getMinor() { return MINOR; }
    public static int getPatch() { return PATCH; }

    /** 1.9+ ise true (BossBar, Title-tam, yeni ses isimleri) */
    public static boolean is1_9Plus()  { return MINOR >= 9; }
    /** 1.13+ ise true (Namespace ses isimleri, Material refactor) */
    public static boolean is1_13Plus() { return MINOR >= 13; }
    /** 1.16+ ise true */
    public static boolean is1_16Plus() { return MINOR >= 16; }
    /** 1.19+ ise true */
    public static boolean is1_19Plus() { return MINOR >= 19; }

    private VersionHelper() {}
}
