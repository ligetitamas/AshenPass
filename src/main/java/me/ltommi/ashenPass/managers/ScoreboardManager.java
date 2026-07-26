package me.ltommi.ashenPass.managers;

import me.ltommi.ashenCore.modules.TextFormatter;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScoreboardManager {
    private final Map<UUID, Scoreboard> boards;

    public ScoreboardManager(){
        boards = new HashMap<>();
    }

    public void createBoard(Player player) {

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        Objective obj = board.registerNewObjective(
                "daily",
                Criteria.DUMMY,
                TextFormatter.Format("&#FA9358&lAshenPass")
        );

        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        boards.put(player.getUniqueId(), board);
        player.setScoreboard(board);
    }

    public void update(Player player) {
        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        Scoreboard board = boards.get(player.getUniqueId());
        if (board == null) return;

        Objective obj = board.getObjective("daily");
        if (obj == null) return;

        board.getEntries().forEach(board::resetScores);
        obj.getScore(TextFormatter.Format("&a")).setScore(13);
        obj.getScore(TextFormatter.Format("&a&a")).setScore(12);
        obj.getScore(TextFormatter.Format("&6&lNapi Küldetések")).setScore(11);
        obj.getScore(TextFormatter.Format("&a&a&a")).setScore(10);

        int index = 0;
        for(ActiveQuest quest : data.getDailyQuests()){
            if(quest.isCompleted()){
                obj.getScore(TextFormatter.Format("  &e#"+(index+1)+" &fKüldetés&6 "+ quest.getProgress()+"/"+quest.getQuest().getRequiredAmount()+" &a✔")).setScore(9-index);
            }
            else{
                obj.getScore(TextFormatter.Format("  &e#"+(index+1)+" &fKüldetés&6 " + quest.getProgress()+"/"+quest.getQuest().getRequiredAmount())).setScore(9-index);
            }

            index++;
        }
        
        obj.getScore(TextFormatter.Format("&a&a&a&a&a")).setScore(4);
        obj.getScore(TextFormatter.Format("&6&lHeti Aktív Küldetés")).setScore(3);
        obj.getScore(TextFormatter.Format("&a&a&a&a&a&a")).setScore(2);
        if(data.getWeeklyActiveQuest()!=null){
            ActiveQuest quest = data.getWeeklyActiveQuest();
            obj.getScore(TextFormatter.Format("  "+quest.getQuest().getDisplayName() + " &6" + quest.getProgress())+ "/" +quest.getQuest().getRequiredAmount()).setScore(1);
        }
        else{
            obj.getScore(TextFormatter.Format("  &c--------------")).setScore(1);
        }

    }

    public void removePlayer(Player player){
        player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
        boards.remove(player.getUniqueId());
    }
}
