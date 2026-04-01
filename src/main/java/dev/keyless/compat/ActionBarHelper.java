package dev.keyless.compat;

import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * ActionBar gönderimi — 1.8'den 1.21+'a kadar uyumlu.
 * Spigot sendMessage API ve NMS yedek yöntemi kullanır.
 */
public final class ActionBarHelper {

    public static void send(Player player, String message) {
        if (player == null || !player.isOnline()) return;
        try {
            if (VersionHelper.is1_9Plus()) {
                sendViaSpigot(player, message);
            } else {
                sendViaNMS18(player, message);
            }
        } catch (Exception ignored) {}
    }

    /**
     * 1.9+ Spigot API ile gönderim.
     * sendMessage(ChatMessageType, BaseComponent...) kullanır.
     */
    private static void sendViaSpigot(Player player, String message) {
        try {
            Class<?> chatMsgType  = Class.forName("net.md_5.bungee.api.ChatMessageType");
            Class<?> textComp     = Class.forName("net.md_5.bungee.api.chat.TextComponent");
            Class<?> baseComp     = Class.forName("net.md_5.bungee.api.chat.BaseComponent");

            Object actionBarType = Enum.valueOf((Class<Enum>) chatMsgType, "ACTION_BAR");

            // TextComponent.fromLegacyText(message) → BaseComponent[]
            Method fromLegacy = textComp.getMethod("fromLegacyText", String.class);
            Object[] components = (Object[]) fromLegacy.invoke(null, message);

            // player.spigot().sendMessage(ChatMessageType, BaseComponent...)
            Object spigot = player.getClass().getMethod("spigot").invoke(player);
            Class<?> spigotClass = spigot.getClass();

            // Metodu al: sendMessage(ChatMessageType, BaseComponent...)
            Method sendMessage = spigotClass.getMethod("sendMessage", chatMsgType, baseComp.arrayType());
            sendMessage.invoke(spigot, actionBarType, components);
        } catch (NoSuchMethodException e) {
            // arrayType() Java 12+ — eski Java 8 için alternatif yol
            try {
                sendViaSpigotLegacy(player, message);
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    /** Java 8 uyumlu spigot actionbar gönderimi */
    private static void sendViaSpigotLegacy(Player player, String message) throws Exception {
        Class<?> chatMsgType = Class.forName("net.md_5.bungee.api.ChatMessageType");
        Class<?> textComp    = Class.forName("net.md_5.bungee.api.chat.TextComponent");
        Class<?> baseComp    = Class.forName("net.md_5.bungee.api.chat.BaseComponent");

        Object actionBarType = Enum.valueOf((Class<Enum>) chatMsgType, "ACTION_BAR");

        Method fromLegacy = textComp.getMethod("fromLegacyText", String.class);
        Object[] components = (Object[]) fromLegacy.invoke(null, message);

        Object spigot = player.getClass().getMethod("spigot").invoke(player);

        // Java 8: java.lang.reflect.Array ile array sınıfı
        Class<?> baseCompArray = java.lang.reflect.Array.newInstance(baseComp, 0).getClass();

        Method sendMessage = spigot.getClass().getMethod("sendMessage", chatMsgType, baseCompArray);
        sendMessage.invoke(spigot, actionBarType, components);
    }

    /** 1.8 NMS tabanlı gönderim */
    private static void sendViaNMS18(Player player, String message) {
        try {
            String version = getVersion();
            Class<?> craftPlayerClass = Class.forName("org.bukkit.craftbukkit." + version + ".entity.CraftPlayer");
            Object handle = craftPlayerClass.getMethod("getHandle").invoke(player);
            Class<?> packetClass = Class.forName("net.minecraft.server." + version + ".PacketPlayOutChat");
            Class<?> chatSerializerClass = Class.forName("net.minecraft.server." + version + ".IChatBaseComponent$ChatSerializer");
            Class<?> chatComponentClass  = Class.forName("net.minecraft.server." + version + ".IChatBaseComponent");

            Object component = chatSerializerClass.getMethod("a", String.class)
                    .invoke(null, "{\"text\":\"" + escapeJson(message) + "\"}");

            Constructor<?> ctor = packetClass.getConstructor(chatComponentClass, byte.class);
            Object packet = ctor.newInstance(component, (byte) 2);

            Object connection = handle.getClass().getField("playerConnection").get(handle);
            Class<?> pktClass = Class.forName("net.minecraft.server." + version + ".Packet");
            connection.getClass().getMethod("sendPacket", pktClass).invoke(connection, packet);
        } catch (Exception ignored) {}
    }

    private static String getVersion() {
        String pkg = org.bukkit.Bukkit.getServer().getClass().getPackage().getName();
        return pkg.substring(pkg.lastIndexOf('.') + 1);
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
