package me.ltommi.ashenPass.listeners.cache;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.managers.ScoreboardManager;
import me.ltommi.ashenPass.utils.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Main.getInstance().getPlayerCache().loadPlayer(player.getUniqueId());

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        if(data.getIsScoreboard()){
            ScoreboardManager sbManager = Main.getInstance().getScoreboardManager();

            sbManager.createBoard(player);
            sbManager.update(player);
        }
    }
}
