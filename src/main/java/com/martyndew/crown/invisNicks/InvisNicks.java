package com.martyndew.crown.invisNicks;

import org.bukkit.event.EventHandler;
import org.bukkit.plugin.java.JavaPlugin;

public final class InvisNicks extends JavaPlugin {

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(new EventListener(), this);
    }
}
