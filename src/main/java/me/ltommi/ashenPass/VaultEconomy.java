package me.ltommi.ashenPass;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class VaultEconomy {

    private static Economy economy;
    private static boolean enabled = false;

    public static boolean init(JavaPlugin plugin) {

        RegisteredServiceProvider<Economy> rsp =
                Bukkit.getServicesManager().getRegistration(Economy.class);

        if (rsp == null) {
            plugin.getLogger().severe("No Economy provider found! VaultEconomy disabled.");
            enabled = false;
            return false;
        }

        economy = rsp.getProvider();
        enabled = economy != null;

        if (enabled) {
            plugin.getLogger().info("VaultEconomy hooked successfully.");
        }

        return enabled;
    }

    public static boolean isEnabled() {
        return enabled && economy != null;
    }

    public static double getBalance(Player player) {
        if (!isEnabled()) return 0.0;
        return economy.getBalance(player);
    }

    public static void give(Player player, double amount) {
        if (!isEnabled()) return;
        economy.depositPlayer(player, amount);
    }

    public static void take(Player player, double amount) {
        if (!isEnabled()) return;
        economy.withdrawPlayer(player, amount);
    }

    public static boolean has(Player player, double amount) {
        if (!isEnabled()) return false;
        return economy.has(player, amount);
    }
}
