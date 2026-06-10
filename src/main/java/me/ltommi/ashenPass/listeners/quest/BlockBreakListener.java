package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        if (data == null) return;

        for (ActiveQuest activeQuest : data.getDailyQuests()) {

            if (activeQuest.isCompleted()) continue;

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.BREAK_BLOCK) continue;

            if (!quest.getTarget().equals(event.getBlock().getType().name())) continue;

            Material placedType = Main.getInstance().getBlockCache().get(event.getBlock().getLocation());

            if (placedType != null && event.getBlock().getType() == placedType) continue;

            activeQuest.incrementProgress(player);

        }
        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.BREAK_BLOCK) return;

            if (!quest.getTarget().equals(event.getBlock().getType().name())) return;

            Material placedType = Main.getInstance().getBlockCache().get(event.getBlock().getLocation());

            if (placedType != null && event.getBlock().getType() == placedType) return;

            activeQuest.incrementProgress(player);
        }
    }
}
