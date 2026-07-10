package me.ltommi.ashenPass.listeners.cache;

import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.managers.ScoreboardManager;
import me.ltommi.ashenPass.utils.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;


public class PlayerQuitListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());

        if(data.getIsScoreboard()){
            ScoreboardManager sbManager = Main.getInstance().getScoreboardManager();

            sbManager.removePlayer(player);
        }

        Main.getInstance().getPlayerCache().unloadPlayer(player.getUniqueId());
    }
}
