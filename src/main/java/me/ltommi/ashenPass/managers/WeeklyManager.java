package me.ltommi.ashenPass.managers;

import me.ltommi.ashenPass.ConfigLoader;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;

public class WeeklyManager {
    private ArrayList<QuestDefinition> weeklyQuests;
    private FileConfiguration config;

    public WeeklyManager(){
        this.weeklyQuests = new ArrayList<>();
        this.config = Main.getInstance().getConfig();

    }

    public void loadQuests(){
        LocalDate refreshTime = LocalDate.parse(config.getString("weekly-quests.reset-date"));

        if(refreshTime.isBefore(LocalDate.now().with(DayOfWeek.MONDAY))){
            ConfigLoader.resetWeeklyQuests();
        }
        else{
            weeklyQuests = ConfigLoader.getWeeklyQuests();
        }
    }

    public ArrayList<QuestDefinition> getWeeklyQuests(){
        return weeklyQuests;
    }

    public QuestDefinition getQuestById(String id){
        for(QuestDefinition quest : weeklyQuests){
            if(quest.getId().equals(id)){
                return quest;
            }
        }
        return null;
    }

    public void activateQuest(Player player, QuestDefinition quest){
        Main.getInstance().getPlayerCache().get(player.getUniqueId()).setWeeklyActiveQuest(new ActiveQuest(quest, 0, false));
        player.sendMessage("Küldetés aktiválva");
    }
}
