package dev.keyless.compat;

import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Title/Subtitle gönderimi — tamamen reflection tabanlı.
 * 1.8 ve 1.9+ API farkını runtime'da tespit eder.
 * Derleme sırasında hiçbir sürüme özgü metoda bağımlılık yoktur.
 */
public final class TitleHelper {

    public static void send(Player player, String title, String subtitle,
                            int fadeIn, int stay, int fadeOut) {
        if (player == null || !player.isOnline()) return;
        try {
            if (VersionHelper.is1_9Plus()) {
                send1_9(player, title, subtitle, fadeIn, stay, fadeOut);
            } else {
                send1_8NMS(player, title, subtitle, fadeIn, stay, fadeOut);
            }
        } catch (Exception ignored) {}
    }

    public static void clear(Player player) {
        if (player == null || !player.isOnline()) return;
        try {
            // resetTitle() 1.9+ metodudur
            Method reset = player.getClass().getMethod("resetTitle");
            reset.invoke(player);
        } catch (Exception ignored) {}
    }

    /**
     * 1.9+ : Player.sendTitle(title, subtitle, fadeIn, stay, fadeOut) reflection ile çağır.
     */
    private static void send1_9(Player player, String title, String subtitle,
                                  int fadeIn, int stay, int fadeOut) throws Exception {
        // 5 parametreli sendTitle (1.9+)
        Method m = player.getClass().getMethod("sendTitle",
                String.class, String.class, int.class, int.class, int.class);
        m.invoke(player, title, subtitle, fadeIn, stay, fadeOut);
    }

    /**
     * 1.8 NMS ile title gönder.
     */
    private static void send1_8NMS(Player player, String title, String subtitle,
                                    int fadeIn, int stay, int fadeOut) throws Exception {
        String version = getVersion();
        Class<?> craftPlayer = Class.forName("org.bukkit.craftbukkit." + version + ".entity.CraftPlayer");
        Object handle = craftPlayer.getMethod("getHandle").invoke(player);
        Object connection = handle.getClass().getField("playerConnection").get(handle);

        Class<?> chatSerializer = Class.forName("net.minecraft.server." + version + ".IChatBaseComponent$ChatSerializer");
        Class<?> chatComponent  = Class.forName("net.minecraft.server." + version + ".IChatBaseComponent");
        Class<?> titlePacket    = Class.forName("net.minecraft.server." + version + ".PacketPlayOutTitle");
        Class<?> enumAction     = null;
        for (Class<?> inner : titlePacket.getDeclaredClasses()) {
            if (inner.isEnum()) { enumAction = inner; break; }
        }
        if (enumAction == null) return;

        Method deserialize = chatSerializer.getMethod("a", String.class);
        Class<?> packetClass = Class.forName("net.minecraft.server." + version + ".Packet");
        Method sendPkt = connection.getClass().getMethod("sendPacket", packetClass);

        // TIMES
        Object timesAction = Enum.valueOf((Class<Enum>) enumAction, "TIMES");
        Object timesPacket = titlePacket.getConstructor(enumAction, int.class, int.class, int.class)
                .newInstance(timesAction, fadeIn, stay, fadeOut);
        sendPkt.invoke(connection, timesPacket);

        // TITLE
        Object titleComp   = deserialize.invoke(null, "{\"text\":\"" + escape(title) + "\"}");
        Object titleAction = Enum.valueOf((Class<Enum>) enumAction, "TITLE");
        Object titlePacketObj = titlePacket.getConstructor(enumAction, chatComponent)
                .newInstance(titleAction, titleComp);
        sendPkt.invoke(connection, titlePacketObj);

        // SUBTITLE
        if (subtitle != null && !subtitle.isEmpty()) {
            Object subComp   = deserialize.invoke(null, "{\"text\":\"" + escape(subtitle) + "\"}");
            Object subAction = Enum.valueOf((Class<Enum>) enumAction, "SUBTITLE");
            Object subPacket = titlePacket.getConstructor(enumAction, chatComponent)
                    .newInstance(subAction, subComp);
            sendPkt.invoke(connection, subPacket);
        }
    }

    private static String getVersion() {
        String pkg = org.bukkit.Bukkit.getServer().getClass().getPackage().getName();
        return pkg.substring(pkg.lastIndexOf('.') + 1);
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\u00a7", "\\u00a7");
    }
}
