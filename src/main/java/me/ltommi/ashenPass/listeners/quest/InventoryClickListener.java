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
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class InventoryClickListener implements Listener {
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        Player player = (Player)event.getWhoClicked();
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        for (ActiveQuest activeQuest : data.getDailyQuests()) {
            if (activeQuest.isCompleted()) continue;

            QuestDefinition quest = activeQuest.getQuest();
            if (quest.getType() != QuestType.COLLECT_ITEM) continue;

            Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                for (String target : quest.getTarget()) {
                    ItemStack item = new ItemStack(Material.valueOf(target));
                    if (player.getInventory().containsAtLeast(item, quest.getRequiredAmount())) {

                        PlayerInventory inv = player.getInventory();

                        for (int i = 0; i < quest.getRequiredAmount(); i++) {
                            inv.removeItem(item);
                        }

                        activeQuest.completeQuest(player);
                    }
                    break;
                }
            });
        }

        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();
            if (quest.getType() != QuestType.COLLECT_ITEM) return;
            Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                for (String target : quest.getTarget()) {
                    ItemStack item = new ItemStack(Material.valueOf(target));
                    if (player.getInventory().containsAtLeast(item, quest.getRequiredAmount())) {

                        PlayerInventory inv = player.getInventory();

                        for (int i = 0; i < quest.getRequiredAmount(); i++) {
                            inv.removeItem(item);
                        }

                        activeQuest.completeQuest(player);
                    }
                    break;
                }
            });
        }
    }
}
