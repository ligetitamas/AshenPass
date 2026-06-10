package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

public class PlayerFishListener implements Listener {
    @EventHandler
    public void onFish(PlayerFishEvent event) {

        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        Player player = event.getPlayer();

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        if (data == null) return;

        for (ActiveQuest activeQuest : data.getDailyQuests()) {
            if (activeQuest.isCompleted()) continue;
            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.CATCH_FISH) continue;

            activeQuest.incrementProgress(player);
        }

        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.CATCH_FISH) return;

            activeQuest.incrementProgress(player);
        }
    }
}
