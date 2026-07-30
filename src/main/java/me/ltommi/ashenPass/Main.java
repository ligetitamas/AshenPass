package me.ltommi.ashenPass;

import me.ltommi.ashenPass.listeners.cache.BlockPlaceListener;
import me.ltommi.ashenPass.listeners.cache.PlayerJoinListener;
import me.ltommi.ashenPass.listeners.cache.PlayerQuitListener;
import me.ltommi.ashenPass.listeners.quest.*;
import me.ltommi.ashenPass.managers.*;
import me.ltommi.ashenPass.placeholder.AshenPassExpansion;
import me.ltommi.ashenPass.utils.player.PlayerCache;
import me.ltommi.ashenPass.utils.quest.QuestCategory;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public final class Main extends JavaPlugin {
    private static Main instance;
    private DatabaseManager databaseManager;
    private DailyManager dailyManager;
    private WeeklyManager weeklyManager;
    private PlayerCache playerCache;
    private final Map<Location, Material> blockCache = new HashMap<>();
    private Map<QuestCategory, ConfigurationSection> categoryConfigs;
    private RewardManager rewardManager;
    private ScoreboardManager scoreboardManager;

    private String PREMIUM_PERMISSION;

    private static final int MAX_WEEKLY_XP = 10;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("dailyQuests.yml", false);
        saveResource("weeklyQuests.yml", false);
        saveResource("categories.yml", false);
        saveResource("freePass.yml", false);

        instance = this;

        databaseManager = new DatabaseManager();
        databaseManager.connect();
        databaseManager.createTables();


        rewardManager = new RewardManager();

        scoreboardManager = new ScoreboardManager();

        dailyManager = new DailyManager();
        dailyManager.loadQuests();

        weeklyManager = new WeeklyManager();
        weeklyManager.loadQuests();

        playerCache = new PlayerCache();

        categoryConfigs = ConfigLoader.getCategories();

        PREMIUM_PERMISSION = ConfigLoader.getPremiumPermission();

        VaultEconomy.init(this);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) { //
            new AshenPassExpansion().register();
        }

        this.getCommand("pass").setExecutor(new PassCommand());

        //cache listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        getServer().getPluginManager().registerEvents(new BlockPlaceListener(), this);

        //quest listeners
        getServer().getPluginManager().registerEvents(new BlockBreakListener(), this);
        getServer().getPluginManager().registerEvents(new CropHarvestListener(), this);
        getServer().getPluginManager().registerEvents(new EnchantItemListener(), this);
        getServer().getPluginManager().registerEvents(new EntityBreedListener(), this);
        getServer().getPluginManager().registerEvents(new EntityDeathListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerFishListener(), this);

        getServer().getPluginManager().registerEvents(new EntityPickupListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryDragListener(), this);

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
    public RewardManager getRewardManager(){
        return rewardManager;
    }
    public ScoreboardManager getScoreboardManager(){
        return scoreboardManager;
    }
    public DailyManager getDailyManager(){ return dailyManager;}
    public WeeklyManager getWeeklyManager(){ return weeklyManager;}
    public PlayerCache getPlayerCache(){
        return playerCache;
    }
    public Map<Location, Material> getBlockCache(){ return blockCache;}
    public Map<QuestCategory, ConfigurationSection> getCategoryConfigs(){
        return categoryConfigs;
    }
    public String getPremium_permission(){
        return PREMIUM_PERMISSION;
    }
    public int getMaxWeeklyXp(){
        return MAX_WEEKLY_XP;
    }
}
