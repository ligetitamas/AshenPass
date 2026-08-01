package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenCore.modules.IAHelper;
import me.ltommi.ashenCore.modules.TextFormatter;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.Reward;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestCategory;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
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
    private static final int[] FREE_PASS_SLOTS = {29,30,31,32,33};
    private static final int[] PREMIUM_PASS_SLOTS = {11,12,13,14,15};
    private static final int[] NEXT_PAGE_SLOTS = {16,25,34};
    private static final int[] PREV_PAGE_SLOTS = {10,19,28};
    private static final int[] XP_BAR_SLOTS = {47,48,49,50,51};

    private Player player;

    private int page;

    public MainMenu(Player player, int page){
        this.player = player;
        this.page = page;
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

        for(int slot : PREV_PAGE_SLOTS){
            gui.addSlotAction(slot, event -> {
                event.setCancelled(true);
                if(!MenuUtils.isPureLeftClick(event)) return;

                if(page>1){
                    page--;
                    loadRewards(gui, page);

                }
            });
        }

        for(int slot : NEXT_PAGE_SLOTS){
            gui.addSlotAction(slot, event -> {
                event.setCancelled(true);
                if(!MenuUtils.isPureLeftClick(event)) return;

                if(page<Main.getInstance().getRewardManager().getMaxPage()){
                    page++;
                    loadRewards(gui, page);
                }
            });
        }


        loadRewards(gui, page);

        gui.setItem(INFO_SLOT, createInfoItem(player));

        gui.setItem(WEEKLY_QUESTS_SLOT, createWeeklyQuestsItem(gui, player));

        ActiveQuest weeklyQuest = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getWeeklyActiveQuest();
        if(weeklyQuest != null){
            gui.setItem(WEEKLY_ACTIVE_SLOT, createWeeklyActiveItem(weeklyQuest));
        }

        renderXpBar(gui);

        return gui;
    }

    private GuiItem createRewardItem(Player player, Reward reward, String type){
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
        ItemStack item;

        if(data.getClaimedRewards().contains(type+reward.getLevel())){
            item = IAHelper.getItem("ashen_gui:tick");
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(TextFormatter.Format(reward.getName()));
            item.setItemMeta(meta);

        }
        else{
            item = reward.getIcon();
        }

        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());

        if(data.getClaimedRewards().contains(type+reward.getLevel())){
            lore.add("");
            lore.add(ChatColor.RED+"Jutalom begyűjtve");
        }
        else if(data.getPassLevel()>= reward.getLevel()){
            meta.setEnchantmentGlintOverride(true);
            lore.add("");
            lore.add(ChatColor.GREEN+"Jutalom elérhető");
        }
        meta.setLore(lore);
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            event.setCancelled(true);

            if(MenuUtils.isPureLeftClick(event)){
                if(type.equals("premium") && !player.hasPermission(Main.getInstance().getPremium_permission())){
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
                }
                else{
                    if(data.getPassLevel()>= reward.getLevel() && !data.isRewardClaimed(type+reward.getLevel())){
                        data.addClaimedReward(type+reward.getLevel());
                        reward.executeReward(player);
                        player.sendMessage(ChatColor.GREEN+"Jutalom begyűjtve");
                        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);

                        new MainMenu(player, page).openMenu();
                    }
                    else{
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
                    }
                }
            }
        });
        return guiItem;
    }

    private void loadRewards(Gui gui, int page){
        int index = 0;
        for(Reward reward : Main.getInstance().getRewardManager().getRewardPage(page, "free")){
            gui.updateItem(FREE_PASS_SLOTS[index], createRewardItem(player,reward, "free"));
            index++;
        }

        index = 0;

        for(Reward reward : Main.getInstance().getRewardManager().getRewardPage(page, "premium")){
            gui.updateItem(PREMIUM_PASS_SLOTS[index], createRewardItem(player,reward, "premium"));
            index++;
        }

    }

    private GuiItem createWeeklyQuestsItem(Gui gui,Player player){
        ItemStack item = new ItemStack(Material.CRAFTING_TABLE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Format("&#FA9358&lHeti Küldetések"));
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            new WeeklyQuestsMenu(player, QuestCategory.FAVAGO).openMenu();
        });
        return guiItem;
    }

    private GuiItem createDailyItem(ActiveQuest quest, int index){
        ItemStack item = quest.isCompleted() ? IAHelper.getItem("ashen_gui:checkbox_tick") :  IAHelper.getItem("ashen_gui:checkbox");
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Format("&#FA9358&l&l#"+(index+1)+"&r&#FA9358&l Küldetés"));

        List<String> lore = new ArrayList<>();
        for(String line : quest.getQuest().getLore()){
            lore.add(TextFormatter.Format(line));
        }
        if(quest.isCompleted()){
            lore.add("");
            lore.add(ChatColor.GREEN+"Küldetés Teljesítve");
        }
        else{
            lore.add("");
            lore.add(TextFormatter.Format("&#D6D9CEÁllapot: &a"+quest.getProgress()+"/"+quest.getQuest().getRequiredAmount()));
        }
        meta.setLore(lore);

        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem();

        return guiItem;
    }
    private GuiItem createWeeklyActiveItem(ActiveQuest quest){

        ItemStack item = quest.getQuest().getIcon();
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextFormatter.Format(quest.getQuest().getDisplayName()));

        List<String> lore = new ArrayList<>();
        for(String line : quest.getQuest().getLore()){
            lore.add(TextFormatter.Format(line));

        }
        lore.add("");
        lore.add(TextFormatter.Format("&#D6D9CEÁllapot: &a"+quest.getProgress()+"/"+quest.getQuest().getRequiredAmount()));
        lore.add(TextFormatter.Format("&cJobb Klikk a feladáshoz"));
        meta.setLore(lore);
        item.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(item).asGuiItem(event -> {
            if(event.isRightClick()){
                PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
                data.setWeeklyActiveQuest(null);
                new MainMenu(player, page).openMenu();
            }
        });

        return guiItem;
    }

    private GuiItem createInfoItem(Player player){
        String tier = player.hasPermission(Main.getInstance().getPremium_permission())? "&#ffde47&lPrémium" : "&#d8d8d8&lIngyenes";
        int level = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getPassLevel();

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setDisplayName(TextFormatter.Format("&#FA9358&lInformációk"));

        meta.setOwningPlayer(player);

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(TextFormatter.Format("&#D6D9CETípus: "+tier));
        lore.add(TextFormatter.Format("&#D6D9CEElőrehaladás: &#9dcf4c&l"+level+". szint"));
        int limit = Main.getInstance().getMaxWeeklyXp() - Main.getInstance().getPlayerCache().get(player.getUniqueId()).getWeeklyCompletedQuests().size();
        lore.add(TextFormatter.Format("&#D6D9CEHeti előrehaladás limit: &a&l"+limit));
        meta.setLore(lore);
        head.setItemMeta(meta);

        GuiItem guiItem = ItemBuilder.from(head).asGuiItem();

        return guiItem;
    }

    private void renderXpBar(Gui gui){
        int xp = Main.getInstance().getPlayerCache().get(player.getUniqueId()).getPassXp() % 1000;
        GuiItem left = ItemBuilder.from(getxpBarItem("left", xp)).asGuiItem();
        GuiItem middle = ItemBuilder.from(getxpBarItem("middle", xp)).asGuiItem();
        GuiItem right = ItemBuilder.from(getxpBarItem("right", xp)).asGuiItem();
        ArrayList<GuiItem> xpbar = new ArrayList<>();
        xpbar.add(left);
        xpbar.add(middle);
        xpbar.add(middle);
        xpbar.add(middle);
        xpbar.add(right);

        for(int i = 0; i<= Math.min(xp/200,5); i++){
            gui.setItem(XP_BAR_SLOTS[i], xpbar.get(i));
        }
    }

    private ItemStack getxpBarItem(String side, int xp){
        ItemStack item = IAHelper.getItem("ashen_gui:xpbar_"+side);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(TextFormatter.Format("&#9dcf4c"+xp+"/1000 xp"));
        item.setItemMeta(meta);

        return item;
    }
}
