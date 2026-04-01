package dev.keyless.managers;

import dev.keyless.KeylessPlugin;
import dev.keyless.world.VoidGenerator;
import org.bukkit.*;
import org.bukkit.entity.Player;

public class LoginWorldManager {

    private final KeylessPlugin plugin;
    private World loginWorld;

    public LoginWorldManager(KeylessPlugin plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        String name = plugin.getConfigManager().getLoginWorldName();
        loginWorld = Bukkit.getWorld(name);

        if (loginWorld == null) {
            plugin.getLogger().info("LoginWorld bulunamadı, oluşturuluyor: " + name);
            loginWorld = createLoginWorld(name);
        } else {
            plugin.getLogger().info("LoginWorld bulundu: " + name);
        }

        if (loginWorld != null) configureWorld();
        else plugin.getLogger().severe("LoginWorld oluşturulamadı!");
    }

    private World createLoginWorld(String name) {
        WorldCreator creator = new WorldCreator(name);
        creator.environment(World.Environment.NORMAL);
        creator.type(WorldType.FLAT);
        creator.generator(new VoidGenerator());
        creator.generateStructures(false);
        World w = creator.createWorld();
        if (w != null) plugin.getLogger().info("LoginWorld oluşturuldu: " + name);
        return w;
    }

    @SuppressWarnings("deprecation")
    private void configureWorld() {
        if (loginWorld == null) return;
        try {
            loginWorld.setGameRuleValue("doDaylightCycle", "false");
            loginWorld.setGameRuleValue("doMobSpawning", "false");
            loginWorld.setGameRuleValue("doWeatherCycle", "false");
            loginWorld.setGameRuleValue("doFireTick", "false");
            loginWorld.setGameRuleValue("fallDamage", "false");
            loginWorld.setGameRuleValue("fireDamage", "false");
            loginWorld.setGameRuleValue("doMobLoot", "false");
            loginWorld.setGameRuleValue("keepInventory", "true");
            loginWorld.setGameRuleValue("naturalRegeneration", "false");
            loginWorld.setGameRuleValue("announceAdvancements", "false");
        } catch (Exception ignored) {}
        loginWorld.setTime(6000);
        loginWorld.setStorm(false);
        loginWorld.setThundering(false);
    }

    public void teleportToLogin(Player player) {
        if (loginWorld == null) {
            plugin.getLogger().warning("LoginWorld null! " + player.getName() + " ışınlanamıyor.");
            player.sendMessage(plugin.getMessagesManager().get("login-world-not-found"));
            return;
        }
        double x     = plugin.getConfigManager().getSpawnX();
        double y     = plugin.getConfigManager().getSpawnY();
        double z     = plugin.getConfigManager().getSpawnZ();
        float  yaw   = plugin.getConfigManager().getSpawnYaw();
        float  pitch = plugin.getConfigManager().getSpawnPitch();
        player.teleport(new Location(loginWorld, x, y, z, yaw, pitch));
    }

    public boolean isInLoginWorld(Player player) {
        return loginWorld != null && loginWorld.equals(player.getWorld());
    }

    public World getLoginWorld() { return loginWorld; }
}
