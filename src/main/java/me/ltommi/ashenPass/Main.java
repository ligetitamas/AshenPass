package me.ltommi.ashenPass;

import me.ltommi.ashenPass.listeners.cache.PlayerJoinListener;
import me.ltommi.ashenPass.listeners.cache.PlayerQuitListener;
import me.ltommi.ashenPass.listeners.quest.BlockBreakListener;
import me.ltommi.ashenPass.listeners.quest.EntityBreedListener;
import me.ltommi.ashenPass.listeners.quest.PlayerFishListener;
import me.ltommi.ashenPass.utils.player.PlayerCache;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    private static Main instance;
    private DatabaseManager databaseManager;
    private DailyManager dailyManager;
    private WeeklyManager weeklyManager;
    private PlayerCache playerCache;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("dailyQuests.yml", false);
        saveResource("weeklyQuests.yml", false);

        instance = this;

        databaseManager = new DatabaseManager();
        databaseManager.connect();
        databaseManager.createTables();

        dailyManager = new DailyManager();
        dailyManager.loadQuests();

        weeklyManager = new WeeklyManager();
        weeklyManager.loadQuests();

        playerCache = new PlayerCache();

        VaultEconomy.init(this);

        this.getCommand("pass").setExecutor(new PassCommand());

        //cache listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        //quest listeners
        getServer().getPluginManager().registerEvents(new BlockBreakListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerFishListener(), this);
        getServer().getPluginManager().registerEvents(new EntityBreedListener(), this);



        getLogger().info("AshenPass enabled");
    }

    @Override
    public void onDisable() {
        databaseManager.disconnect();
    }

    public static Main getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    public DailyManager getDailyManager(){ return dailyManager;}
    public WeeklyManager getWeeklyManager(){ return weeklyManager;}
    public PlayerCache getPlayerCache(){
        return playerCache;
    }
}
