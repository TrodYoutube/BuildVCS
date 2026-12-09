package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BvcsListener implements Listener {

    private final BuildVCS plugin;
    private final Map<UUID,Selection> selections = new HashMap<>();

    public BvcsListener(BuildVCS plugin){
        this.plugin = plugin;
    }

    @EventHandler
    public void PlayerInteractEvent(PlayerInteractEvent event){

        if (event.getItem() == null){
            return ;
        }
        NamespacedKey namespacedKey = new NamespacedKey(plugin, "wand");
        if (!event.getItem().getPersistentDataContainer().has(namespacedKey, PersistentDataType.BOOLEAN)){
            return ;
        }
        if (event.getClickedBlock() == null){
            return ;
        }
        UUID uuid = event.getPlayer().getUniqueId();
        Selection selection = selections.get(uuid);
        if (selection == null){
            selections.put(uuid, new Selection());
            return ;
        }

        if (event.getAction().isLeftClick()){
            selection.setPos1(event.getClickedBlock().getLocation());
            event.setCancelled(true);
            Location pos = selection.getPos1();
            int x = pos.getBlockX();
            int y = pos.getBlockY();
            int z = pos.getBlockZ();
            event.getPlayer().sendMessage("Pos1 : " + x + ", " + y + ", " + z);
            return ;
        }
        if (event.getAction().isRightClick()){
            selection.setPos2(event.getClickedBlock().getLocation());
            Location pos = selection.getPos2();
            int x = pos.getBlockX();
            int y = pos.getBlockY();
            int z = pos.getBlockZ();
            event.getPlayer().sendMessage("Pos2 : " + x + ", " + y + ", " + z);
            return ;
        }
    }
}
