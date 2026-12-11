package fr.timeo.buildvcs;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BuildVCS extends JavaPlugin {

    @Override
    public void onEnable(){
        SelectionManager selectionManager = new SelectionManager();
        CommitManager commitManager = new CommitManager();
        GhostRenderer ghostRenderer = new GhostRenderer();
        RepositoryManager repositoryManager = new RepositoryManager();
        registerCommand("bvcs", new BvcsCommand(this, selectionManager, commitManager, ghostRenderer, repositoryManager));
        getServer().getPluginManager().registerEvents(new BvcsListener(this, selectionManager), this);
    }
}
