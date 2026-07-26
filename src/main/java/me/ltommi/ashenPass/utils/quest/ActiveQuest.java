package me.ltommi.ashenPass.utils.quest;


import me.ltommi.ashenCore.modules.TextFormatter;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.VaultEconomy;
import me.ltommi.ashenPass.utils.player.PlayerData;
import org.bukkit.Sound;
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
         completeQuest(player);
        }

        Main.getInstance().getScoreboardManager().update(player);
    }

    private void completeQuest(Player player){
        isCompleted = true;

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        if(data.getWeeklyActiveQuest() == this){
            data.setWeeklyActiveQuest(null);
            data.addWeeklyCompletedQuest(this.quest);
        }
        else{
            data.addDailyCompletedQuest();
        }

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);

        player.sendTitle(
            TextFormatter.Format("&aKüldetés Teljesítve"),
            TextFormatter.Format(quest.getDisplayName()),
            10,60,10
        );

        giveReward(player);
    }

    private void giveReward(Player player){
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        VaultEconomy.give(player, quest.getMoneyReward());

        if(data.getWeeklyCompletedQuests().size() <= Main.getInstance().getMaxWeeklyXp()){
            data.addPassXp(quest.getXpReward());
        }
    }

}
