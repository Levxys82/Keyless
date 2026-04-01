package dev.keyless.auth;

import dev.keyless.KeylessPlugin;
import dev.keyless.compat.SoundHelper;
import dev.keyless.models.Account;
import dev.keyless.models.AuthSession;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuthHandler {

    private final KeylessPlugin plugin;
    private final Map<UUID, BukkitTask> timeoutTasks  = new HashMap<>();
    private final Map<UUID, BukkitTask> bossBarTasks  = new HashMap<>();

    public AuthHandler(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    // ================================================================
    //   JOIN
    // ================================================================
    public void handleJoin(final Player player) {
            // Login sistemi DISABLED ise hiçbir şey yapma
            if (plugin.getConfigManager().isLoginDisabled()) return;

        // bypass yetkisi var mı?
        if (player.hasPermission("keyless.bypass")) return;

        String name = player.getName();
        UUID   uuid = player.getUniqueId();

        // --- Premium kontrol ---
        if (plugin.getConfigManager().isPremiumEnabled()) {
            Account existing = plugin.getAccountManager().getAccount(name);

            boolean isPremium = detectPremium(player);

            // Premium lock — cracked girişi engelle
            if (existing != null && existing.isLocked()
                    && existing.getType() == Account.AccountType.PREMIUM && !isPremium) {
                sendPremiumLockedMessages(player);
                scheduleKick(player, plugin.getMessagesManager().getRaw("premium-locked-kick")
                        .replace("{discord}", plugin.getConfigManager().getDiscordLink()));
                return;
            }

            // Premium oyuncu → otomatik giriş
            if (isPremium) {
                if (existing == null) {
                    plugin.getAccountManager().registerPremium(name, uuid, getIp(player));
                }
                plugin.getSessionManager().setLoggedIn(uuid);
                player.sendMessage(plugin.getMessagesManager().get("premium-auto-login"));
                sendToLobby(player);
                return;
            }
        }

        // --- Normal akış: LoginWorld ---
        Account acc = plugin.getAccountManager().getAccount(name);

        // Sıkışan premium hesap: şifresi boş premium hesap + premium devre dışı
        // Bu durumda hesabı sıfırla ve yeniden kayıt ettir
        if (acc != null
                && acc.getType() == Account.AccountType.PREMIUM
                && (acc.getHashedPassword() == null || acc.getHashedPassword().isEmpty())
                && !plugin.getConfigManager().isPremiumEnabled()) {
            plugin.getLogger().info(name + " icin bos sifre premium hesabi silindi, yeniden kayit ettiriliyor.");
            plugin.getAccountManager().deleteAccount(name);
            acc = null;
        }

        boolean registering = (acc == null);

        plugin.getLoginWorldManager().teleportToLogin(player);
        plugin.getEffectManager().disableTab(player); // ← ekle

        // Gizle
        if (plugin.getConfigManager().isMakeInvisible()) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(player)) online.hidePlayer(player);
            }
        }

        AuthSession session = plugin.getSessionManager().create(uuid, name, registering);

        int timeout = plugin.getConfigManager().getLoginTimeout();

        // Gecikimeli başlat (ışınlanma + ekran yüklensin)
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;

            // Hoşgeldin
            player.sendMessage(plugin.getMessagesManager().get("welcome", "{player}", name));

            if (registering) {
                player.sendMessage(plugin.getMessagesManager().get("register-prompt"));
                plugin.getEffectManager().sendTitle(player, "register");
            } else {
                player.sendMessage(plugin.getMessagesManager().get("login-prompt"));
                plugin.getEffectManager().sendTitle(player, "login");
            }

            plugin.getEffectManager().showBossBar(player, timeout);
            plugin.getEffectManager().startActionBar(player, registering);
            plugin.getEffectManager().showScoreboard(player, registering, timeout);

        }, 20L);

        startTimeoutTask(player, timeout);
        startBossBarTask(player, timeout);
    }

    // ================================================================
    //   CHAT
    // ================================================================
    public void handleChat(Player player, String message) {
        AuthSession session = plugin.getSessionManager().get(player.getUniqueId());
        if (session == null) return;

        if (session.isRegistering()) {
            handleRegister(player, session, message);
        } else {
            handleLogin(player, session, message);
        }
    }

    // ================================================================
    //   KAYIT
    // ================================================================
    private void handleRegister(Player player, AuthSession session, String input) {
        int minLen = plugin.getConfigManager().getMinPassLen();
        int maxLen = plugin.getConfigManager().getMaxPassLen();

        switch (session.getState()) {

            case WAITING_PASSWORD:
                if (input.length() < minLen) {
                    player.sendMessage(plugin.getMessagesManager().get(
                            "register-password-too-short", "{min}", String.valueOf(minLen)));
                    return;
                }
                if (input.length() > maxLen) {
                    player.sendMessage(plugin.getMessagesManager().get(
                            "register-password-too-long", "{max}", String.valueOf(maxLen)));
                    return;
                }
                session.setFirstPassword(input);
                session.setState(AuthSession.State.WAITING_CONFIRM_PASSWORD);
                player.sendMessage(plugin.getMessagesManager().get("register-confirm-prompt"));
                break;

            case WAITING_CONFIRM_PASSWORD:
                if (!input.equals(session.getFirstPassword())) {
                    player.sendMessage(plugin.getMessagesManager().get("register-password-mismatch"));
                    session.setState(AuthSession.State.WAITING_PASSWORD);
                    session.setFirstPassword(null);
                    player.sendMessage(plugin.getMessagesManager().get("register-prompt"));
                    return;
                }
                if (plugin.getConfigManager().isEmailRequested()) {
                    session.setState(AuthSession.State.WAITING_EMAIL);
                    player.sendMessage(plugin.getMessagesManager().get("register-email-prompt"));
                    if (!plugin.getConfigManager().isEmailRequired()) {
                        player.sendMessage(plugin.getMessagesManager().get("register-email-skip"));
                    }
                } else {
                    completeRegistration(player, session, "");
                }
                break;

            case WAITING_EMAIL:
                String email = "atla".equalsIgnoreCase(input.trim()) ? "" : input.trim();
                completeRegistration(player, session, email);
                break;

            default:
                break;
        }
    }

    private void completeRegistration(Player player, AuthSession session, String email) {
        UUID uuid = player.getUniqueId();
        plugin.getAccountManager().register(player.getName(), uuid, session.getFirstPassword(), email, getIp(player));
        plugin.getSessionManager().setLoggedIn(uuid);

        cancelTasks(uuid);
        plugin.getEffectManager().clearAll(player);

        // Efektler
        plugin.getEffectManager().sendTitle(player, "register-success");
        playSound(player, "register-success");

        // Körlük
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 1, false, false));

        player.sendMessage(plugin.getMessagesManager().get("register-success"));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) sendToLobby(player);
        }, 60L);
    }

    // ================================================================
    //   GİRİŞ
    // ================================================================
    private void handleLogin(Player player, AuthSession session, String password) {
        UUID uuid = player.getUniqueId();
        Account acc = plugin.getAccountManager().getAccount(player.getName());

        if (acc == null) {
            player.sendMessage(plugin.getMessagesManager().get("admin-player-not-registered",
                    "{player}", player.getName()));
            return;
        }

        if (plugin.getAccountManager().checkPassword(acc, password)) {
            plugin.getAccountManager().updateLastLogin(acc, getIp(player));
            plugin.getSessionManager().setLoggedIn(uuid);

            cancelTasks(uuid);
            plugin.getEffectManager().clearAll(player);

            plugin.getEffectManager().sendTitle(player, "login-success");
            playSound(player, "login-success");
            player.sendMessage(plugin.getMessagesManager().get("login-success"));

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) sendToLobby(player);
            }, 40L);

        } else {
            session.incrementFailedAttempts();
            int remaining = plugin.getConfigManager().getMaxAttempts() - session.getFailedAttempts();

            playSound(player, "wrong-password");
            plugin.getEffectManager().sendTitle(player, "wrong-password",
                    "{attempts}", String.valueOf(remaining));
            player.sendMessage(plugin.getMessagesManager().get(
                    "login-wrong-password", "{attempts}", String.valueOf(remaining)));

            if (session.getFailedAttempts() >= plugin.getConfigManager().getMaxAttempts()
                    && plugin.getConfigManager().isKickOnMax()) {
                cancelTasks(uuid);
                String kickMsg = plugin.getMessagesManager().getRaw("login-kick-max-attempts");
                scheduleKick(player, kickMsg);
            }
        }
    }

    // ================================================================
    //   QUIT
    // ================================================================
    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        cancelTasks(uuid);
        plugin.getEffectManager().clearAll(player);
        plugin.getSessionManager().logout(uuid);

        // Görünürlüğü geri al
        if (plugin.getConfigManager().isMakeInvisible()) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(player);
            }
        }
    }

    // ================================================================
    //   LOBBYYE GÖNDER
    // ================================================================
    public void sendToLobby(Player player) {
        // Görünürlüğü geri al
        if (plugin.getConfigManager().isMakeInvisible()) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(player);
            }
        }

        String type = plugin.getConfigManager().getLoginType();
        if ("SERVER".equalsIgnoreCase(type)) {
            sendToServer(player, plugin.getConfigManager().getLoginServer());
        } else {
            sendToWorld(player, plugin.getConfigManager().getLoginWorld());
        }
    }

    private void sendToWorld(Player player, String worldName) {
        org.bukkit.World world = Bukkit.getWorld(worldName);
        if (world == null) {
            player.sendMessage(plugin.getMessagesManager().get(
                    "lobby-world-not-found", "{world}", worldName));
            plugin.getLogger().warning("Lobby dunyasi bulunamadi: " + worldName);
            return;
        }
        player.teleport(world.getSpawnLocation());
    }

    private void sendToServer(Player player, String serverName) {
        try {
            ByteArrayOutputStream b   = new ByteArrayOutputStream();
            DataOutputStream      out = new DataOutputStream(b);
            out.writeUTF("Connect");
            out.writeUTF(serverName);
            player.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
        } catch (Exception e) {
            plugin.getLogger().warning("BungeeCord mesaji gonderilemedi: " + e.getMessage());
        }
    }

    // ================================================================
    //   YARDIMCI METODLAR
    // ================================================================
    /**
     * Premium tespiti.
     *
     * KURAL: Sunucu offline modda çalışıyorsa (crack sunucu) VE
     * "premium.only-in-online-mode=true" ise ASLA premium algılanmaz.
     * Bu sayede crack oyuncular yanlışlıkla premium olarak işaretlenmez.
     */
    private boolean detectPremium(Player player) {
        boolean onlineMode = Bukkit.getServer().getOnlineMode();

        // Offline mod sunucuda yalnızca Floodgate kontrol et
        if (!onlineMode && plugin.getConfigManager().isPremiumOnlineOnly()) {
            return checkFloodgate(player);
        }

        // Floodgate (GeyserMC/Bedrock)
        if (checkFloodgate(player)) return true;

        // Online mod sunucu → Mojang doğruladı, herkes premium
        if (onlineMode) return true;

        // Offline modda ve only-in-online-mode=false ise Paper profil ile kontrol
        try {
            java.lang.reflect.Method getProfile = player.getClass().getMethod("getPlayerProfile");
            Object profile = getProfile.invoke(player);
            java.lang.reflect.Method hasTextures = profile.getClass().getMethod("hasTextures");
            return (boolean) hasTextures.invoke(profile);
        } catch (Exception ignored) {}

        return false;
    }

    private boolean checkFloodgate(Player player) {
        if (!plugin.getConfigManager().isFloodgateAutoLogin()) return false;
        try {
            Class<?> api = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            return (boolean) api.getMethod("isFloodgatePlayer", UUID.class)
                    .invoke(instance, player.getUniqueId());
        } catch (Exception ignored) {}
        return false;
    }

    private void sendPremiumLockedMessages(Player player) {
        player.sendMessage(plugin.getMessagesManager().get("premium-locked-1"));
        player.sendMessage(plugin.getMessagesManager().get("premium-locked-2"));
        player.sendMessage(plugin.getMessagesManager().get("premium-locked-discord",
                "{discord}", plugin.getConfigManager().getDiscordLink()));
        player.sendMessage(plugin.getMessagesManager().get("premium-locked-email",
                "{email}", plugin.getConfigManager().getEmailLink()));
    }

    private void scheduleKick(Player player, String message) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) player.kickPlayer(message);
        }, 40L);
    }

    private void playSound(Player player, String key) {
        if (!plugin.getConfigManager().isSoundEnabled(key)) return;
        SoundHelper.play(player,
                plugin.getConfigManager().getSoundName(key),
                plugin.getConfigManager().getSoundNameLegacy(key),
                plugin.getConfigManager().getSoundVolume(key),
                plugin.getConfigManager().getSoundPitch(key));
    }

    private String getIp(Player player) {
        return player.getAddress() != null ? player.getAddress().getHostString() : "unknown";
    }

    // ================================================================
    //   TIMEOUT / BOSSBAR GÖREVLERİ
    // ================================================================
    private void startTimeoutTask(Player player, int timeoutSeconds) {
        UUID uuid = player.getUniqueId();
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            if (plugin.getSessionManager().isLoggedIn(uuid)) return;
            cancelBossBarTask(uuid);
            plugin.getEffectManager().clearAll(player);
            plugin.getSessionManager().remove(uuid);
            playSound(player, "timeout");
            String kickMsg = plugin.getMessagesManager().getRaw("login-timeout");
            player.kickPlayer(kickMsg);
        }, timeoutSeconds * 20L);
        timeoutTasks.put(uuid, task);
    }

    private void startBossBarTask(Player player, int totalSeconds) {
        UUID uuid = player.getUniqueId();
        final int[] remaining = {totalSeconds};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || plugin.getSessionManager().isLoggedIn(uuid)) {
                cancelBossBarTask(uuid);
                return;
            }
            remaining[0]--;
            if (remaining[0] < 0) { cancelBossBarTask(uuid); return; }
            plugin.getEffectManager().updateBossBar(player, remaining[0], totalSeconds);
            plugin.getEffectManager().updateActionBarTimer(player, remaining[0]);
        }, 20L, 20L);
        bossBarTasks.put(uuid, task);
    }

    public void cancelTasks(UUID uuid) {
        cancelTimeoutTask(uuid);
        cancelBossBarTask(uuid);
    }

    private void cancelTimeoutTask(UUID uuid) {
        BukkitTask t = timeoutTasks.remove(uuid);
        if (t != null) t.cancel();
    }

    private void cancelBossBarTask(UUID uuid) {
        BukkitTask t = bossBarTasks.remove(uuid);
        if (t != null) t.cancel();
    }
}
