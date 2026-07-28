package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryDragListener implements Listener {
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        Player player = (Player)event.getWhoClicked();
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        for (ActiveQuest activeQuest : data.getDailyQuests()) {
            if (activeQuest.isCompleted()) continue;

            QuestDefinition quest = activeQuest.getQuest();
            if (quest.getType() != QuestType.COLLECT_ITEM) continue;

            for(String target : quest.getTarget()){
                if(player.getInventory().containsAtLeast(new ItemStack(Material.valueOf(target)), quest.getRequiredAmount())){
                    Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                        activeQuest.completeQuest(player);
                    });
                    break;
                }
            }
        }

        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();
            if (quest.getType() != QuestType.COLLECT_ITEM) return;
            for(String target : quest.getTarget()){
                if(player.getInventory().containsAtLeast(new ItemStack(Material.valueOf(target)), quest.getRequiredAmount())){
                    Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                        activeQuest.completeQuest(player);
                    });

                    return;
                }
            }

        }
    }
}
