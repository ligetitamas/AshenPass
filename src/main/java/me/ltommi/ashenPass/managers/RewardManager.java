package me.ltommi.ashenPass.managers;

import me.ltommi.ashenPass.ConfigLoader;
import me.ltommi.ashenPass.utils.Reward;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RewardManager {
    private Map<Integer, Reward> freePass;
    private Map<Integer, Reward> premiumPass;

    public RewardManager(){
        freePass = new LinkedHashMap<>();
        ConfigurationSection rewardsSection = ConfigLoader.getFreeRewards();

        for(String rewardLevel : rewardsSection.getKeys(false)){
            freePass.put(Integer.parseInt(rewardLevel), new Reward(Integer.parseInt(rewardLevel), rewardsSection.getConfigurationSection(rewardLevel)));
        }

        premiumPass = new LinkedHashMap<>();
        rewardsSection = ConfigLoader.getPremiumRewards();

        for(String rewardLevel : rewardsSection.getKeys(false)){
            premiumPass.put(Integer.parseInt(rewardLevel), new Reward(Integer.parseInt(rewardLevel), rewardsSection.getConfigurationSection(rewardLevel)));
        }
    }
    public int getMaxLevel(){
        return freePass.size();
    }

    public int getMaxPage(){
        return (int)Math.ceil(freePass.size()/5);
    }

    public Reward getReward(int level, String type){
        if(type.equals("free")){
            return freePass.get(level);
        }
        else{
            return premiumPass.get(level);
        }
    }
    public List<Reward> getRewardPage(int page, String type){

        List<Reward> rewards = new ArrayList<>();
        int itemsPerPage = 5;

        int from = (page - 1) * itemsPerPage + 1;
        int to = page * itemsPerPage;

        for (int i = from; i <= to; i++) {
            rewards.add(getReward(i,type));
        }
        return rewards;
    }
}
