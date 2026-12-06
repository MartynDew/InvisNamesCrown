package com.martyndew.crown.invisNicks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

public final class InvisNicks extends JavaPlugin {

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(new EventListener(), this);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                hideFromTab(player);
            }
        }
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            showInTab(player);
        }
    }

    /// ВСПОМОГАШКИ

    public static void hideFromTab(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.unlistPlayer(target);
        }
    }

    public static void showInTab(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.listPlayer(target);
        }
    }
}
