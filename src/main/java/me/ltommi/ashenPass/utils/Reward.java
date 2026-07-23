package me.ltommi.ashenPass.utils;

import me.ltommi.ashenCore.modules.IAHelper;
import me.ltommi.ashenCore.modules.TextFormatter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;

public class Reward {
    private int level;
    private ItemStack icon;
    private ArrayList<String> commands;

    public Reward(int level,ConfigurationSection section){
        this.level = level;

        String iconID = section.getString("icon");
        ItemStack icon;
        if(iconID.contains(":")){
            icon = IAHelper.getItem(iconID);
        }
        else{
            icon = new ItemStack(Material.valueOf(iconID));
        }
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName(TextFormatter.Format(section.getString("display_name")));
        meta.setLore(section.getStringList("lore"));
        icon.setItemMeta(meta);

        this.icon = icon;

        this.commands = new ArrayList<>(section.getStringList("commands"));
    }
    public ItemStack getIcon(){
        return icon;
    }
    public int getLevel(){
        return level;
    }

    public void executeReward(Player player){
        for(String command : commands){
            String consoleCommand = command.replace("%PLAYER%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), consoleCommand);
        }
    }
}
