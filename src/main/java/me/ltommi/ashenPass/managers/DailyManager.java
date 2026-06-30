package me.ltommi.ashenPass.managers;

import me.ltommi.ashenPass.ConfigLoader;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DailyManager {
    private ArrayList<QuestDefinition> dailyQuests;
    private FileConfiguration config;

    public DailyManager(){
        this.dailyQuests = new ArrayList<>();
        this.config = Main.getInstance().getConfig();

    }

    public void loadQuests(){
        LocalDate refreshTime = LocalDate.parse(config.getString("daily-quests.reset-date"));
        List<String> quests = config.getStringList("daily-quests.quests");

        if(quests.isEmpty() || refreshTime.isBefore(LocalDate.now())){
            refreshQuests();
        }
        else{
            for(String questId : quests){
                dailyQuests.add(ConfigLoader.getDailyQuest(questId));
            }
        }
    }

    private void refreshQuests(){
        Main.getInstance().getDatabaseManager().resetDailyTable();
        ConfigLoader.resetDailyQuests();

        List<String> dailyKeys = new ArrayList<>(ConfigLoader.getDailyQuestKeys());
        ArrayList<String> questKeys = new ArrayList<>();
        while(questKeys.size()<4){
            int r = ThreadLocalRandom.current().nextInt(0, dailyKeys.size());

            String key = dailyKeys.get(r);

            if(!questKeys.contains(key)){
                questKeys.add(key);
                ConfigLoader.saveDailyQuest(key);
            }
        }

        for(String key : questKeys){
            dailyQuests.add(ConfigLoader.getDailyQuest(key));
        }
        Main.getInstance().getConfig().set("daily-quests.reset-date", LocalDate.now().toString());
        Main.getInstance().saveConfig();


    }

    public ArrayList<QuestDefinition> getDailyQuests(){
        return dailyQuests;
    }

    public QuestDefinition getQuestById(String id){
        for(QuestDefinition quest : dailyQuests){
            if(quest.getId().equals(id)) {
                return quest;
            }
        }
        return null;
    }
}
