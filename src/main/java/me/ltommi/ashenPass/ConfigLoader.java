package me.ltommi.ashenPass;

import me.ltommi.ashenPass.utils.quest.QuestCategory;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

public class ConfigLoader {
    public static QuestDefinition getDailyQuest(String id){
        File file = new File(Main.getInstance().getDataFolder(), "dailyQuests.yml");
        FileConfiguration questsConfig = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection questSection = questsConfig.getConfigurationSection("quests."+id);

        QuestDefinition quest = new QuestDefinition(
                QuestCategory.NONE,
                id,
                questSection.getString("name",""),
                questSection.getString("icon"),
                questSection.getStringList("lore"),
                QuestType.valueOf(questSection.getString("type")),
                questSection.getStringList("target"),
                questSection.getInt("amount"),
                questSection.getInt("xp"),
                questSection.getInt("money")
        );

        return quest;
    }

    public static String getPremiumPermission(){
        return Main.getInstance().getConfig().getString("premium-permission");
    }

    public static Set<String> getDailyQuestKeys(){

        File file = new File(Main.getInstance().getDataFolder(), "dailyQuests.yml");
        FileConfiguration questsConfig = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = questsConfig.getConfigurationSection("quests");

        return section.getKeys(false);
    }

    public static ArrayList<QuestDefinition> getWeeklyQuests(){
        File file = new File(Main.getInstance().getDataFolder(), "weeklyQuests.yml");
        FileConfiguration questsConfig = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection questsSection = questsConfig.getConfigurationSection("quests");
        ArrayList<QuestDefinition> weeklyQuests = new ArrayList<>();

        for(String id : questsSection.getKeys(false)){
            ConfigurationSection questSection = questsSection.getConfigurationSection(id);

            weeklyQuests.add(new QuestDefinition(
                    QuestCategory.valueOf(questSection.getString("category","NONE")),
                    id,
                    questSection.getString("name",""),
                    questSection.getString("icon"),
                    questSection.getStringList("lore"),
                    QuestType.valueOf(questSection.getString("type")),
                    questSection.getStringList("target"),
                    questSection.getInt("amount"),
                    questSection.getInt("xp"),
                    questSection.getInt("money")
            ));
        }
        return weeklyQuests;
    }
    public static ConfigurationSection getFreeRewards(){
        File file = new File(Main.getInstance().getDataFolder(), "freePass.yml");
        FileConfiguration rewardConfig = YamlConfiguration.loadConfiguration(file);
        return rewardConfig.getConfigurationSection("rewards");
    }

    public static ConfigurationSection getPremiumRewards() {
        File file = new File(Main.getInstance().getDataFolder(), "premiumPass.yml");
        FileConfiguration rewardConfig = YamlConfiguration.loadConfiguration(file);
        return rewardConfig.getConfigurationSection("rewards");
    }

    public static void saveDailyQuest(String id){
        FileConfiguration config = Main.getInstance().getConfig();

        List<String> quests = config.getStringList("daily-quests.quests");

        quests.add(id);

        config.set("daily-quests.quests", quests);
        Main.getInstance().saveConfig();
    }
    public static void resetDailyQuests(){
        FileConfiguration config = Main.getInstance().getConfig();
        config.set("daily-quests.quests", null);
        Main.getInstance().saveConfig();
    }
    public static void resetWeeklyQuests(){
        FileConfiguration config = Main.getInstance().getConfig();
        Main.getInstance().getDatabaseManager().resetWeeklyTable();
        config.set("weekly-quests.reset-date", LocalDate.now().with(DayOfWeek.MONDAY).toString());
        Main.getInstance().saveConfig();
    }
    public static Map<QuestCategory, ConfigurationSection> getCategories(){
        File file = new File(Main.getInstance().getDataFolder(), "categories.yml");
        FileConfiguration categoryConfig = YamlConfiguration.loadConfiguration(file);
        Map<QuestCategory, ConfigurationSection> categories = new LinkedHashMap<>();
        for(String category : categoryConfig.getConfigurationSection("categories").getKeys(false)){
            categories.put(QuestCategory.valueOf(category), categoryConfig.getConfigurationSection("categories."+category));
        }
        return categories;
    }
}
