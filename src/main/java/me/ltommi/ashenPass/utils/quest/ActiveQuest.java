package me.ltommi.ashenPass.utils.quest;


import me.ltommi.ashenPass.VaultEconomy;
import org.bukkit.entity.Player;

public class ActiveQuest {

    private QuestDefinition quest;
    private int progress;
    private boolean isCompleted;

    public ActiveQuest(QuestDefinition quest, int progress, boolean isCompleted) {
        this.quest = quest;
        this.progress = progress;
        this.isCompleted = isCompleted;
    }

    public QuestDefinition getQuest() {
        return quest;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isCompleted(){
        return isCompleted;
    }

    public void incrementProgress(Player player){
        progress++;

        if(progress >= quest.getRequiredAmount()){
            isCompleted = true;

            giveReward(player);

        }
    }
    private void giveReward(Player player){
        VaultEconomy.give(player, quest.getMoneyReward());
    }
}
