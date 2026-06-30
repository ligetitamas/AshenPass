package me.ltommi.ashenPass.utils.quest;


import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.VaultEconomy;
import me.ltommi.ashenPass.utils.player.PlayerData;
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

            PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

            if(data.getWeeklyActiveQuest() == this){
                data.setWeeklyActiveQuest(null);
                data.addWeeklyCompletedQuest(this.quest);
            }

            giveReward(player);

        }
    }
    private void giveReward(Player player){
        VaultEconomy.give(player, quest.getMoneyReward());
        Main.getInstance().getPlayerCache().get(player.getUniqueId()).addPassXp(quest.getXpReward());
    }

}
