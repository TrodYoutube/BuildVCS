package fr.timeo.buildvcs;

import org.bukkit.plugin.java.JavaPlugin;

public class BuildVCS extends JavaPlugin {

    @Override
    public void onEnable(){
        registerCommand("bvcs", new BvcsCommand(this));
        getServer().getPluginManager().registerEvents(new BvcsListener(this), this);
    }
}
