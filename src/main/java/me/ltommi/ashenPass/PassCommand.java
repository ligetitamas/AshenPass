package me.ltommi.ashenPass;

import me.ltommi.ashenPass.menus.MainMenu;
import me.ltommi.ashenPass.menus.WeeklyQuestsMenu;
import me.ltommi.ashenPass.utils.quest.ActiveQuest;
import me.ltommi.ashenPass.utils.quest.QuestCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class PassCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player)){
            sender.sendMessage("Command can only be run ingame");
            return true;
        }
        Player player = (Player)sender;

        if(args.length == 0) {
            new MainMenu(player, 1).openMenu();
            return true;
        }
        if(args.length == 1){
            if(args[0].equals("weekly")) {

                new WeeklyQuestsMenu(player, QuestCategory.FAVAGO).openMenu();
                return true;
            }
        }
        return true;
    }
}

