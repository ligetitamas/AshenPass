package me.ltommi.ashenPass.listeners.cache;

import me.ltommi.ashenPass.Main;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockPlaceListener implements Listener {
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {

        Location loc = event.getBlock().getLocation();

        Main.getInstance().getBlockCache().put(loc, event.getBlock().getType());
    }
}
