package fr.timeo.buildvcs;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BuildVCS extends JavaPlugin {
    private GhostRenderer ghostRenderer = new GhostRenderer(this);

    @Override
    public void onEnable(){
        SelectionManager selectionManager = new SelectionManager();
        CommitManager commitManager = new CommitManager();
        RepositoryManager repositoryManager = new RepositoryManager();
        registerCommand("bvcs", new BvcsCommand(this, selectionManager, commitManager, ghostRenderer, repositoryManager));
        getServer().getPluginManager().registerEvents(new BvcsListener(this, selectionManager, ghostRenderer), this);
    }

    @Override
    public void onDisable(){
        ghostRenderer.clearAll();
    }
}
