package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.TextFormatter;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestCategory;
import me.ltommi.ashenPass.utils.quest.QuestDefinition;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WeeklyQuestsMenu {
    private static final String GUI_TITLE = ":offset_-8::pass_quests_gui:";

    private final Player player;
    private final PlayerData playerData;
    private final QuestCategory selectedCategory;
    private static int[] CATEGORY_SLOTS= {10,11,12,13,14,15,16};
    private static  int[] QUEST_SLOTS = { 19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42};
    private static int INFO_SLOT = 0;
    private static int WEEKLY_ACTIVE_SLOT = 18;

    public WeeklyQuestsMenu(Player player, QuestCategory category){
        this.player = player;
        this.playerData = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        this.selectedCategory = category;
    }

    public void openMenu(){
        createMenu().open(player);
    }

    private Gui createMenu(){
        Gui gui = Gui.gui()
                .title(Component.text(GUI_TITLE))
                .rows(6)
                .create();

        MenuUtils.lockGui(gui);

        ArrayList<QuestDefinition> quests = Main.getInstance().getWeeklyManager().getWeeklyQuests();

        gui.setItem(INFO_SLOT, createInfoItem(player));

        ActiveQuest weeklyQuest = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getWeeklyActiveQuest();
        if(weeklyQuest != null){
            gui.setItem(WEEKLY_ACTIVE_SLOT, createWeeklyActiveItem(weeklyQuest));
        }

        int index = 0;
        for(Map.Entry<QuestCategory, ConfigurationSection> category : Main.getInstance().getCategoryConfigs().entrySet()){
            gui.setItem(CATEGORY_SLOTS[index], createCategoryItem(category.getKey(), category.getValue(), gui, player));
            index++;
        }

        index = 0;
        for(QuestDefinition quest : quests){
            if(quest.getCategory() == selectedCategory){
                gui.setItem(QUEST_SLOTS[index],createQuestItem(quest));
                index++;
            }
        }
        return gui;
    }
    private GuiItem createCategoryItem(QuestCategory category, ConfigurationSection config, Gui gui, Player player){
        ItemStack item = new ItemStack(Material.valueOf(config.getString("icon")));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Color(config.getString("display_name")));
        List<String> lore = new ArrayList<>();
        for(String line : config.getStringList("lore")){
            lore.add(TextFormatter.Color(line));
        }
        if(category == selectedCategory){
            meta.setEnchantmentGlintOverride(true);
        }
        meta.setLore(lore);
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            event.setCancelled(true);
            new WeeklyQuestsMenu(player, category).openMenu();
        });

        return guiItem;
    }

    private GuiItem createQuestItem(QuestDefinition quest){
        ItemStack item = quest.getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(quest.getDisplayName());
        List<String> lore = new ArrayList<>(quest.getLore());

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
                new WeeklyQuestsMenu(player, selectedCategory).openMenu();
            }
        });

        return guiItem;
    }
    private GuiItem createWeeklyActiveItem(ActiveQuest quest){

        ItemStack item = quest.getQuest().getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Color("&#FA9358Heti Küldetés"));

        List<String> lore = new ArrayList<>();
        for(String line : quest.getQuest().getLore()){
            lore.add(TextFormatter.Color(line));
        }
        lore.add(ChatColor.WHITE+""+quest.getProgress()+"/"+quest.getQuest().getRequiredAmount());
        meta.setLore(lore);
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem();

        return guiItem;
    }

    private GuiItem createInfoItem(Player player){
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setDisplayName(TextFormatter.Color("&#FA9358Információk"));

        meta.setOwningPlayer(player);

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(TextFormatter.Color("&#314158Pass szint blablabla"));
        meta.setLore(lore);
        head.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(head).asGuiItem();

        return guiItem;
    }
}
