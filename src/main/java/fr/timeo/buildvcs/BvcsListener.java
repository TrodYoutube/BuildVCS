package fr.timeo.buildvcs;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BvcsListener implements Listener {

    private final BuildVCS plugin;
    private final SelectionManager selectionManager;
    private final GhostRenderer ghostRenderer;
    public BvcsListener(BuildVCS plugin, SelectionManager selectionManager, GhostRenderer ghostRenderer){
        this.plugin = plugin;
        this.selectionManager = selectionManager;
        this.ghostRenderer = ghostRenderer;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event){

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
        Selection selection = selectionManager.getOrCreate(uuid);


        if (event.getAction().isLeftClick()){
            selection.setPos1(event.getClickedBlock().getLocation());
            event.setCancelled(true);
            Location pos = selection.getPos1();
            int x = pos.getBlockX();
            int y = pos.getBlockY();
            int z = pos.getBlockZ();
            Messages.send(event.getPlayer(), Messages.text("Position 1 set to ").append(Messages.value(x + ", " + y + ", " + z)));

        }
        if (event.getAction().isRightClick()){
            selection.setPos2(event.getClickedBlock().getLocation());
            Location pos = selection.getPos2();
            event.setCancelled(true);
            int x = pos.getBlockX();
            int y = pos.getBlockY();
            int z = pos.getBlockZ();
            Messages.send(event.getPlayer(), Messages.text("Position 2 set to ").append(Messages.value(x + ", " + y + ", " + z)));
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event){
        if (!(event.getInventory().getHolder() instanceof MenuHolder menu)){
            return ;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)){
            return ;
        }
        int page = menu.getPage();
        List<Commit> commits = menu.getRepository().getCommits();

        if (event.getRawSlot() == 53){
            if ((page + 1) * 45 < commits.size()){
                Bukkit.getScheduler().runTask(plugin, () -> player.openInventory(new MenuHolder(menu.getRepository(), (page + 1)).getInventory()));
                return ;
            }
        }
        if (event.getRawSlot() == 45){
            if (page > 0){
                Bukkit.getScheduler().runTask(plugin, () -> player.openInventory(new MenuHolder(menu.getRepository(), (page - 1)).getInventory()));
                return ;
            }
        }
        if (event.getRawSlot() == 49){
            Bukkit.getScheduler().runTask(plugin, () -> player.closeInventory());
            return ;
        }
        return ;
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event){
        if (event.getInventory().getHolder() instanceof MenuHolder){
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuitServer(PlayerQuitEvent event){
        ghostRenderer.clear(event.getPlayer());
        selectionManager.delete(event.getPlayer().getUniqueId());
        return ;
    }

}
