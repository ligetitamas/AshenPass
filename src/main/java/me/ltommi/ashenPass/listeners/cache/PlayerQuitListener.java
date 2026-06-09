package me.ltommi.ashenPass.listeners.cache;

import me.ltommi.ashenPass.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;


public class PlayerQuitListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Main.getInstance().getPlayerCache().unloadPlayer(event.getPlayer().getUniqueId());
    }

}
