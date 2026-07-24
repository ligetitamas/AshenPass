package me.ltommi.ashenPass.managers;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private HikariDataSource dataSource;

    public void connect() {

        Logger hikariLogger = Logger.getLogger("com.zaxxer.hikari");
        hikariLogger.setLevel(Level.WARNING);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/ashen_mc");
        config.setUsername("ashen_admin");
        config.setPassword("AaQr7]OqO-OKm]tqns!qRKGp18!");

        // pool settings
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(1800000);
        config.setConnectionTimeout(10000);

        // mysql optimizations
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");

        dataSource = new HikariDataSource(config);

        Bukkit.getLogger().info("Connected to database!");
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void createTables() {
        createPlayerTable();
        createDailyTable();
        createWeeklyTable();
        createRewardsTable();
    }

    private void createPlayerTable(){
        String sql = """
            
                CREATE TABLE IF NOT EXISTS ashenPass_player_data (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  player_uuid VARCHAR(64) NOT NULL UNIQUE,
                  pass_xp INT NOT NULL DEFAULT 0,
                  toggle_scoreboard BOOLEAN NOT NULL DEFAULT TRUE,
                  completed_daily INT NOT NULL DEFAULT 0,
                  completed_weekly INT NOT NULL DEFAULT 0
              );
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    private void createDailyTable(){
        String sql = """
    
            CREATE TABLE IF NOT EXISTS ashenPass_daily_data (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_uuid VARCHAR(64) NOT NULL,
                quest_id VARCHAR(64) NOT NULL,
                progress INT NOT NULL
            );
    """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }
    public void resetDailyTable(){
        String sql = "TRUNCATE TABLE ashenPass_daily_data";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    private void createWeeklyTable(){
        String sql = """
    
            CREATE TABLE IF NOT EXISTS ashenPass_weekly_data (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_uuid VARCHAR(64) NOT NULL,
                quest_id VARCHAR(64) NOT NULL,
                progress INT NOT NULL
            );
    """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    private void createRewardsTable(){
        String sql = """
    
            CREATE TABLE IF NOT EXISTS ashenPass_rewards_data (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_uuid VARCHAR(36) NOT NULL,
                reward_level VARCHAR(36) NOT NULL
            );
    """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    public void resetWeeklyTable(){
        String sql = "TRUNCATE TABLE ashenPass_weekly_data";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    public void disconnect() {

        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }

        Bukkit.getLogger().info("Disconnected database!");
    }

    public PlayerData loadPlayer(UUID uuid) {

        ArrayList<ActiveQuest> dailyQuests = getPlayerDailyProgress(uuid);
        ArrayList<ActiveQuest> weeklyQuests = getPlayerWeeklyProgress(uuid);
        ArrayList<QuestDefinition> weeklyCompletedQuests = new ArrayList<>();
        ActiveQuest weeklyActiveQuest = null;
        for(ActiveQuest quest : weeklyQuests){
            if(!quest.isCompleted()){
                weeklyActiveQuest = quest;
            }
            else{
                weeklyCompletedQuests.add(quest.getQuest());
            }
        }
        int bpXp = getPlayerPassXp(uuid);
        ArrayList<String> claimedRewards = getPlayerClaimedRewards(uuid);

        boolean toggleScoreboard = getPlayerScoreboard(uuid);

        int completed_daily = getPlayerCompletedQuests(uuid, "daily");
        int completed_weekly = getPlayerCompletedQuests(uuid, "weekly");

        return new PlayerData(uuid, dailyQuests, weeklyCompletedQuests, weeklyActiveQuest, bpXp, claimedRewards, toggleScoreboard, completed_daily, completed_weekly);
    }

    private boolean getPlayerScoreboard(UUID uuid){
        boolean toggleScoreboard = false;
        String sql = "SELECT toggle_scoreboard FROM ashenPass_player_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    toggleScoreboard = rs.getBoolean("toggle_scoreboard");
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load daily quests: " + e.getMessage());
        }

        return toggleScoreboard;
    }

    private ArrayList<ActiveQuest> getPlayerDailyProgress(UUID uuid) {

        Map<String, Integer> progressMap = new HashMap<>();

        String sql = "SELECT quest_id, progress FROM ashenPass_daily_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    String questId = rs.getString("quest_id");
                    int progress = rs.getInt("progress");
                    progressMap.put(questId, progress);
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load daily quests: " + e.getMessage());
        }

        ArrayList<ActiveQuest> result = new ArrayList<>();

        for (QuestDefinition quest : Main.getInstance().getDailyManager().getDailyQuests()) {
            int progress = progressMap.getOrDefault(quest.getId(), 0);
            boolean isCompleted = false;

            if(progress >= quest.getRequiredAmount()){
                isCompleted = true;
            }

            result.add(new ActiveQuest(quest, progress, isCompleted));
        }

        return result;
    }

    private ArrayList<ActiveQuest> getPlayerWeeklyProgress(UUID uuid){
        Map<String, Integer> progressMap = new HashMap<>();

        String sql = "SELECT quest_id, progress FROM ashenPass_weekly_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    String questId = rs.getString("quest_id");
                    int progress = rs.getInt("progress");
                    progressMap.put(questId, progress);
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load daily quests: " + e.getMessage());
        }

        ArrayList<ActiveQuest> result = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : progressMap.entrySet()) {
            QuestDefinition quest = Main.getInstance().getWeeklyManager().getQuestById(entry.getKey());

            boolean isCompleted = false;

            if (entry.getValue() >= quest.getRequiredAmount()) {
                isCompleted = true;
            }

            ActiveQuest activeQuest = new ActiveQuest(quest, entry.getValue(), isCompleted);

            result.add(activeQuest);
        }

        return result;
    }

    private ArrayList<String> getPlayerClaimedRewards(UUID uuid){
        ArrayList<String> claimedRewards = new ArrayList<>();

        String sql = "SELECT * FROM ashenPass_rewards_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    String rewardLevel = rs.getString("reward_level");
                    claimedRewards.add(rewardLevel);
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load daily quests: " + e.getMessage());
        }

        return claimedRewards;
    }

    private int getPlayerPassXp(UUID uuid){
        int passXp = 0;

        String sql = "SELECT * FROM ashenPass_player_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    passXp = rs.getInt("pass_xp");
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load daily quests: " + e.getMessage());
        }

        return passXp;
    }

    private int getPlayerCompletedQuests(UUID uuid, String type){
        int completed = 0;

        String sql = "SELECT * FROM ashenPass_player_data WHERE player_uuid = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    completed = rs.getInt("completed_"+type);
                }
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to load player data: " + e.getMessage());
        }

        return completed;
    }

    public void savePlayer(PlayerData data) {
        saveDailyProgress(data);
        saveWeeklyProgress(data);
        saveClaimedRewards(data);
        savePlayerData(data);
    }
    private void saveDailyProgress(PlayerData data){
        String deleteSql = "DELETE FROM ashenPass_daily_data WHERE player_uuid = ?";

        String insertSql = """
        INSERT INTO ashenPass_daily_data (player_uuid, quest_id, progress)
        VALUES (?, ?, ?)
    """;

        try (Connection connection = getConnection()) {

            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setString(1, data.getUuid().toString());
                delete.executeUpdate();
            }

            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {

                for (ActiveQuest quest : data.getDailyQuests()) {

                    insert.setString(1, data.getUuid().toString());
                    insert.setString(2, quest.getQuest().getId());
                    insert.setInt(3, quest.getProgress());

                    insert.addBatch();
                }

                insert.executeBatch();
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }
    private void saveWeeklyProgress(PlayerData data){
        String deleteSql = "DELETE FROM ashenPass_weekly_data WHERE player_uuid = ?";

        String insertSql = """
        INSERT INTO ashenPass_weekly_data (player_uuid, quest_id, progress)
        VALUES (?, ?, ?)
    """;

        try (Connection connection = getConnection()) {

            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setString(1, data.getUuid().toString());
                delete.executeUpdate();
            }

            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {

                for (QuestDefinition quest : data.getWeeklyCompletedQuests()) {

                    insert.setString(1, data.getUuid().toString());
                    insert.setString(2, quest.getId());
                    insert.setInt(3, quest.getRequiredAmount());

                    insert.addBatch();
                }

                if(data.getWeeklyActiveQuest() != null){
                    ActiveQuest quest = data.getWeeklyActiveQuest();
                    insert.setString(1, data.getUuid().toString());
                    insert.setString(2, quest.getQuest().getId());
                    insert.setInt(3, quest.getProgress());

                    insert.addBatch();
                }

                insert.executeBatch();
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }
    private void saveClaimedRewards(PlayerData data){
        String deleteSql = "DELETE FROM ashenPass_rewards_data WHERE player_uuid = ?";

        String insertSql = """
        INSERT INTO ashenPass_rewards_data (player_uuid, reward_level)
        VALUES (?, ?)
    """;

        try (Connection connection = getConnection()) {

            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setString(1, data.getUuid().toString());
                delete.executeUpdate();
            }

            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {

                for (String level : data.getClaimedRewards()) {

                    insert.setString(1, data.getUuid().toString());
                    insert.setString(2, level);

                    insert.addBatch();
                }

                insert.executeBatch();
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }
    private void savePlayerData(PlayerData data){
        String deleteSql = "DELETE FROM ashenPass_player_data WHERE player_uuid = ?";

        String insertSql = """
        INSERT INTO ashenPass_player_data (player_uuid, pass_xp, toggle_scoreboard, completed_daily, completed_weekly)
        VALUES (?, ?, ?, ?,?)
    """;

        try (Connection connection = getConnection()) {

            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setString(1, data.getUuid().toString());
                delete.executeUpdate();
            }

            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {

                insert.setString(1, data.getUuid().toString());
                insert.setInt(2, data.getPassXp());
                insert.setBoolean(3, data.getIsScoreboard());
                insert.setInt(4, data.getCompleted_daily());
                insert.setInt(5, data.getCompleted_weekly());

                insert.addBatch();
                insert.executeBatch();
            }

        } catch (SQLException e) {
            Bukkit.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }

}
