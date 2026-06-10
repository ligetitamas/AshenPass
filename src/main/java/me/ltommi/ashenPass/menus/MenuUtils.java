package me.ltommi.ashenPass.menus;

import dev.triumphteam.gui.guis.Gui;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuUtils {
    public static void lockGui(Gui gui){
        gui.setDefaultClickAction(event ->{
            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
            }

            if (event.getClickedInventory().equals(gui.getInventory())) {
                event.setCancelled(true);
            }
        });

        gui.setDragAction(event -> {
            int topSize = event.getView().getTopInventory().getSize();

            for (int slot : event.getRawSlots()) {
                if (slot < topSize) {
                    event.setCancelled(true);
                    return;
                }
            }
        });
    }
    public static boolean isPureLeftClick(InventoryClickEvent event) {
        if (event.getClick() == ClickType.LEFT || event.getClick() != ClickType.DOUBLE_CLICK){
            return true;
        }
        return false;
    }
}
