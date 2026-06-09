package me.ltommi.ashenPass.listeners.cache;

import me.ltommi.ashenPass.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Main.getInstance().getPlayerCache().loadPlayer(event.getPlayer().getUniqueId());
    }
}
