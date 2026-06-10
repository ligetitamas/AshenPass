package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class WeeklyQuestsMenu {
    private static final String GUI_TITLE = ":offset_-8::pass_weekly_quests:";

    private final Player player;
    private final PlayerData playerData;


    public WeeklyQuestsMenu(Player player){
        this.player = player;
        this.playerData = Main.getInstance().getPlayerCache().get(player.getUniqueId());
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

        ArrayList<QuestDefinition> quests = Main.getInstance().getWeeklyManager().getWeeklyQuests();

        for(QuestDefinition quest : quests){
            gui.addItem(createQuestItem(quest));
        }

        return gui;
    }

    private GuiItem createQuestItem(QuestDefinition quest){
        ItemStack item = quest.getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(quest.getDisplayName());
        List<String> lore = new ArrayList<String>(quest.getLore());

        if(playerData.getWeeklyCompletedQuests().contains(quest)){
            lore.add("");
            lore.add(ChatColor.GREEN+"Küldetés Teljesítve");
            meta.setEnchantmentGlintOverride(true);
        }
        meta.setLore(lore);

        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            event.setCancelled(true);
            if(MenuUtils.isPureLeftClick(event)){
                if(playerData.getWeeklyCompletedQuests().contains(quest) || playerData.getWeeklyActiveQuest() != null){
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
                    return;
                }
                Main.getInstance().getWeeklyManager().activateQuest(player,quest);
            }
        });

        return guiItem;
    }
}
