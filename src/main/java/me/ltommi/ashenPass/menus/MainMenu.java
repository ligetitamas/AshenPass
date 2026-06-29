package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.TextFormatter;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestCategory;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class MainMenu {

    private static final String GUI_TITLE = ":offset_-8::pass_menu_gui:";
    private static final int[] QUEST_SLOTS = {9, 18, 27, 36};
    private static final int INFO_SLOT = 17;
    private static final int WEEKLY_ACTIVE_SLOT = 44;
    private static final int WEEKLY_QUESTS_SLOT = 35;

    public Player player;

    public MainMenu(Player player){
        this.player = player;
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

        ArrayList<ActiveQuest> quests = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getDailyQuests();

        for(int i = 0; i<quests.size(); i++){
            gui.setItem(QUEST_SLOTS[i], createDailyItem(quests.get(i), i));
        }

        gui.setItem(INFO_SLOT, createInfoItem(player));

        gui.setItem(WEEKLY_QUESTS_SLOT, createWeeklyQuestsItem(gui, player));

        ActiveQuest weeklyQuest = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getWeeklyActiveQuest();
        if(weeklyQuest != null){
            gui.setItem(WEEKLY_ACTIVE_SLOT, createWeeklyActiveItem(weeklyQuest));
        }

        return gui;
    }

    private GuiItem createWeeklyQuestsItem(Gui gui,Player player){
        ItemStack item = new ItemStack(Material.CRAFTING_TABLE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Color("&#FA9358Heti Küldetések"));
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            gui.close(player);
            new WeeklyQuestsMenu(player, QuestCategory.FAVAGO).openMenu();
        });;
        return guiItem;
    }

    private GuiItem createDailyItem(ActiveQuest quest, int index){
        ItemStack item = quest.getQuest().getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Color("&#FA9358#"+(index+1)+" Küldetés"));

        List<String> lore = new ArrayList<>();
        for(String line : quest.getQuest().getLore()){
            lore.add(TextFormatter.Color(line));
        }
        lore.add(ChatColor.WHITE+""+quest.getProgress()+"/"+quest.getQuest().getRequiredAmount());

        if(quest.isCompleted()){
            lore.add("");
            lore.add(ChatColor.GREEN+"Küldetés Teljesítve");
            meta.setEnchantmentGlintOverride(true);
        }
        meta.setLore(lore);

        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem();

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
