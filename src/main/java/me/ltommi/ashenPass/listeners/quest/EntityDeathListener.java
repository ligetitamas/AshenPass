package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class EntityDeathListener implements Listener {
    @EventHandler
    public void onBlockBreak(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        if (data == null) return;

        for (ActiveQuest activeQuest : data.getDailyQuests()) {
            if (activeQuest.isCompleted()) continue;
            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.KILL_MOB) continue;

            if (!quest.getTarget().equals(event.getEntity().getType().name())) continue;

            activeQuest.incrementProgress(player);

        }
        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.KILL_MOB) return;

            if(quest.getTarget().equals("ANY")){
                activeQuest.incrementProgress(player);
            }
            else if (quest.getTarget().equals(event.getEntity().getType().name())){
                activeQuest.incrementProgress(player);
            }


        }
    }
}
