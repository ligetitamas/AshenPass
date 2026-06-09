package me.ltommi.ashenPass.utils.player;

import me.ltommi.ashenPass.utils.quest.ActiveQuest;

import java.util.ArrayList;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private ArrayList<ActiveQuest> dailyQuests;
    private int bpXp;

    public PlayerData(UUID uuid, ArrayList<ActiveQuest> quests) {
        this.uuid = uuid;
        this.dailyQuests = quests;
    }

    public UUID getUuid() { return uuid; }

    public ArrayList<ActiveQuest> getDailyQuests() { return dailyQuests; }

    public int getBpXp() { return bpXp; }

    public void addBpXp(int amount) {
        this.bpXp += amount;
    }
}
