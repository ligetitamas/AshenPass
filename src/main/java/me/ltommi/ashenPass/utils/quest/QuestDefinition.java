package me.ltommi.ashenPass.utils.quest;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class QuestDefinition {

    private final QuestCategory category;
    private final String id;
    private final String displayName;
    private final String icon;
    private final List<String> lore;
    private final QuestType type;
    private final List<String> target;

    private final int requiredAmount;

    private final int xpReward;
    private final double moneyReward;

    public QuestDefinition(QuestCategory category, String id, String displayName, String icon, List<String> lore, QuestType type, List<String> target, int requiredAmount, int xpReward, double moneyReward) {
        this.category = category;
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.lore = lore;
        this.type = type;
        this.target = target;
        this.requiredAmount = requiredAmount;
        this.xpReward = xpReward;
        this.moneyReward = moneyReward;
    }

    public QuestCategory getCategory(){
        return category;
    }
    public String getId() { return id; }
    public String getDisplayName(){ return displayName;}
    public ItemStack getIcon(){ return new ItemStack(Material.valueOf(icon));}
    public List<String> getLore(){return lore;}
    public QuestType getType() { return type; }
    public boolean isTarget(String id) { return target.contains(id); }
    public List<String>getTarget(){
        return target;
    }
    public int getRequiredAmount() { return requiredAmount; }
    public int getXpReward() { return xpReward; }
    public double getMoneyReward() { return moneyReward; }
}
