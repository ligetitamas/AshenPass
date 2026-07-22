package me.ltommi.ashenPass.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.ltommi.ashenPass.Main;
import me.ltommi.ashenPass.utils.player.PlayerData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AshenPassExpansion extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "ashenPass";
    }

    @Override
    public @NotNull String getAuthor() {
        return "ltommi";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("completed_daily")) {
            PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
            int value = data.getCompleted_daily();

            return String.valueOf(value);
        }
        if (params.equalsIgnoreCase("completed_weekly")) {
            PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
            int value = data.getCompleted_weekly();

            return String.valueOf(value);
        }
        if (params.equalsIgnoreCase("completed_all")) {
            PlayerData data = Main.getInstance().getPlayerCache().get(player.getUniqueId());
            int value = data.getCompleted_all();

            return String.valueOf(value);
        }
        return null;
    }
}
