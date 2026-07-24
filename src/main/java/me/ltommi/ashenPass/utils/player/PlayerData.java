package me.ltommi.ashenPass.utils.player;

import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private ArrayList<ActiveQuest> dailyQuests;
    private ArrayList<QuestDefinition> weeklyCompletedQuests;
    private ActiveQuest weeklyActiveQuest;
    private ArrayList<String> claimedRewards;
    private int passXp;
    private boolean toggleScoreboard;

    private int completed_daily;
    private int completed_weekly;
    private int completed_all;

    public PlayerData(UUID uuid, ArrayList<ActiveQuest> quests, ArrayList<QuestDefinition> weeklyCompletedQuests, ActiveQuest weeklyActiveQuest, int bpXp, ArrayList<String> claimedRewards, boolean toggleScoreboard, int completed_daily, int completed_weekly) {
        this.uuid = uuid;
        this.dailyQuests = quests;
        this.weeklyCompletedQuests = weeklyCompletedQuests;
        this.weeklyActiveQuest = weeklyActiveQuest;
        this.passXp = bpXp;
        this.claimedRewards = claimedRewards;
        this.toggleScoreboard = toggleScoreboard;

        this.completed_daily = completed_daily;
        this.completed_weekly = completed_weekly;
        this.completed_all = completed_daily+completed_weekly;
    }

    public UUID getUuid() { return uuid; }

    public ArrayList<ActiveQuest> getDailyQuests() { return dailyQuests; }

    public ArrayList<QuestDefinition> getWeeklyCompletedQuests(){
        return weeklyCompletedQuests;
    }
    public void addWeeklyCompletedQuest(QuestDefinition quest){
        weeklyCompletedQuests.add(quest);
        completed_weekly++;
    }
    public ActiveQuest getWeeklyActiveQuest(){
        return weeklyActiveQuest;
    }

    public void setWeeklyActiveQuest(ActiveQuest quest){
        weeklyActiveQuest = quest;
    }


    public int getPassXp() { return passXp; }

    public void addPassXp(int amount) {
        this.passXp += amount;
    }
    public int getPassLevel(){
        return passXp/1000;
    }
    public ArrayList<String> getClaimedRewards(){
        return claimedRewards;
    }
    public void addClaimedReward(String level){
        claimedRewards.add(level);
    }
    public boolean isRewardClaimed(String level){
        return claimedRewards.contains(level);
    }
    public boolean getIsScoreboard() {
        return toggleScoreboard;
    }

    public int getCompleted_daily(){
        return completed_daily;
    }

    public int getCompleted_weekly(){
        return completed_weekly;
    }

    public int getCompleted_all(){
        return completed_all;
    }

    public void setScoreboard(boolean toggleScore) {
        toggleScoreboard = toggleScore;
    }

    public void addDailyCompletedQuest() {
        completed_daily++;
    }
}
