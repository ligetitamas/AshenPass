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
import java.util.List;

public class Reward {
    private int level;
    private ItemStack icon;
    private int amount;
    private ArrayList<String> commands;
    private String name;

    public Reward(int level,ConfigurationSection section){
        this.level = level;
        this.name = section.getString("display_name");
        this.amount = section.getInt("amount", 1);

        String iconID = section.getString("icon");
        ItemStack icon;
        if(iconID.contains(":")){
            icon = IAHelper.getItem(iconID);
            icon.setAmount(amount);
        }
        else{
            icon = new ItemStack(Material.valueOf(iconID.toUpperCase()), amount);
        }
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName(TextFormatter.Format(name));
        List<String> lore = new ArrayList<>();
        for(String line : section.getStringList("lore")){
            lore.add(TextFormatter.Format(line));
        }
        meta.setLore(lore);
        icon.setItemMeta(meta);

        this.icon = icon;

        this.commands = new ArrayList<>(section.getStringList("commands"));
    }
    public ItemStack getIcon(){
        return new ItemStack(icon);
    }
    public int getLevel(){
        return level;
    }
    public String getName(){
        return name;
    }

    public void executeReward(Player player){
        for(String command : commands){
            String consoleCommand = command.replace("%PLAYER%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), consoleCommand);
        }
    }
}
