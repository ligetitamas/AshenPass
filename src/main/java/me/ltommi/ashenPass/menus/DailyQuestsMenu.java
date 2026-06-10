package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class DailyQuestsMenu {

    private static final String GUI_TITLE = ":offset_-8::pass_daily_quests:";
    private static final int[] QUEST_SLOTS = {9, 10, 11, 12};

    public Player player;

    public DailyQuestsMenu(Player player){
        this.player = player;
    }

    public void openMenu(){
        createMenu().open(player);
    }

    private Gui createMenu(){
        Gui gui = Gui.gui()
                .title(Component.text(GUI_TITLE))
                .rows(3)
                .create();

        MenuUtils.lockGui(gui);

        ArrayList<ActiveQuest> quests = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getDailyQuests();

        for(int i = 0; i<quests.size(); i++){
            gui.setItem(QUEST_SLOTS[i], createQuestItem(quests.get(i), i));
        }

        return gui;
    }

    private GuiItem createQuestItem(ActiveQuest quest, int index){
        ItemStack item = quest.getQuest().getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN+"#"+(index+1)+" Küldetés");

        List<String> lore = new ArrayList<String>(quest.getQuest().getLore());
        lore.add("");
        lore.add(ChatColor.WHITE+""+quest.getProgress()+"/"+quest.getQuest().getRequiredAmount());

        if(quest.isCompleted()){
            meta.setEnchantmentGlintOverride(true);
            lore.add(ChatColor.GREEN+"Küldetés Teljesítve");
        }
        meta.setLore(lore);

        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem();

        return guiItem;
    }
}
