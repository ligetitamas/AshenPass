package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class CropHarvestListener implements Listener {
    @EventHandler
    public void onCropBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();

        if (!(block.getBlockData() instanceof Ageable ageable)) return;
        if (ageable.getAge() != ageable.getMaximumAge()) return;

        Player player = event.getPlayer();
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        if (data == null) return;

        for (ActiveQuest activeQuest : data.getDailyQuests()) {

            if (activeQuest.isCompleted()) continue;

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.HARVEST_CROP) continue;

            if (!quest.getTarget().equals(event.getBlock().getType().name())) continue;

            activeQuest.incrementProgress(player);
        }
        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.HARVEST_CROP) return;

            if (!quest.getTarget().equals(event.getBlock().getType().name())) return;

            activeQuest.incrementProgress(player);
        }

    }
}
