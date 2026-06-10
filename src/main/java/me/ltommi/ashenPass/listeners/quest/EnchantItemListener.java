package me.ltommi.ashenPass.listeners.quest;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import me.ltommi.ashenPass.utils.quest.QuestType;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;

import java.util.Map;

public class EnchantItemListener implements Listener {
    @EventHandler
    public void onEnchant(EnchantItemEvent event) {

        Player player = event.getEnchanter();

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        if (data == null) return;

        for (ActiveQuest activeQuest : data.getDailyQuests()) {
            if (activeQuest.isCompleted()) continue;
            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.ENCHANT) continue;

            Map<Enchantment, Integer> enchants = event.getEnchantsToAdd();

            if (quest.getTarget().equals("ANY") ){
                activeQuest.incrementProgress(player);
            }
            else if(enchants.containsKey(Registry.ENCHANTMENT.get(NamespacedKey.minecraft(quest.getTarget().toLowerCase())))){
                activeQuest.incrementProgress(player);
            }
        }
        if(data.getWeeklyActiveQuest() != null){
            ActiveQuest activeQuest = data.getWeeklyActiveQuest();

            QuestDefinition quest = activeQuest.getQuest();

            if (quest.getType() != QuestType.ENCHANT) return;

            Map<Enchantment, Integer> enchants = event.getEnchantsToAdd();

            if (quest.getTarget().equals("ANY") ){
                activeQuest.incrementProgress(player);
            }
            else if(enchants.containsKey(Registry.ENCHANTMENT.get(NamespacedKey.minecraft(quest.getTarget().toLowerCase())))){
                activeQuest.incrementProgress(player);
            }
        }

    }

}
