package me.ltommi.ashenPass.utils.player;

import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;

import java.util.ArrayList;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private ArrayList<ActiveQuest> dailyQuests;
    private ArrayList<QuestDefinition> weeklyCompletedQuests;
    private ActiveQuest weeklyActiveQuest;
    private int bpXp;

    public PlayerData(UUID uuid, ArrayList<ActiveQuest> quests, ArrayList<QuestDefinition> weeklyCompletedQuests, ActiveQuest weeklyActiveQuest) {
        this.uuid = uuid;
        this.dailyQuests = quests;
        this.weeklyCompletedQuests = weeklyCompletedQuests;
        this.weeklyActiveQuest = weeklyActiveQuest;
    }

    public UUID getUuid() { return uuid; }

    public ArrayList<ActiveQuest> getDailyQuests() { return dailyQuests; }

    public ArrayList<QuestDefinition> getWeeklyCompletedQuests(){
        return weeklyCompletedQuests;
    }
    public void addWeeklyCompletedQuest(QuestDefinition quest){
        weeklyCompletedQuests.add(quest);
    }
    public ActiveQuest getWeeklyActiveQuest(){
        return weeklyActiveQuest;
    }

    public void setWeeklyActiveQuest(ActiveQuest quest){
        weeklyActiveQuest = quest;
    }


    public int getBpXp() { return bpXp; }

    public void addBpXp(int amount) {
        this.bpXp += amount;
    }
}
