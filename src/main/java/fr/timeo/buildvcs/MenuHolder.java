package fr.timeo.buildvcs;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MenuHolder implements InventoryHolder {

    private final Inventory inventory;

    public MenuHolder(Repository repository){
        this.inventory = Bukkit.createInventory(this, 54, Component.text("Log: " + repository.getName()));
        List<Commit> commits = repository.getCommits();
        inventory.setItem(53, createItem(Material.FEATHER, "Next", null));
        inventory.setItem(45, createItem(Material.FEATHER, "Previous", null));
        inventory.setItem(50, createItem(Material.RED_DYE, "Exit", null));
        int count = commits.size();
        for (int x = 0; x <= 44; x++){
            if (x >= commits.size()){
                return ;
            }
            if (repository.getHead() == commits.size() - 1 - x){
                inventory.setItem(x, createHead(commits.get(commits.size() - 1 - x), count, true));
            }
            else {
                inventory.setItem(x, createHead(commits.get(commits.size() - 1 - x), count, false));
            }
            count--;
        }
    }
    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private ItemStack createItem(Material material, String name, String label){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null){
            meta.displayName(Component.text(name));
            if (label != null){
                meta.lore(List.of(Component.text(label)));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createHead(Commit commit, int count, boolean isHead){
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
        String date = formatter.format(commit.getTime());
        String author = Bukkit.getOfflinePlayer(commit.getAuthor()).getName();
        meta.setOwningPlayer(Bukkit.getOfflinePlayer(commit.getAuthor()));
        meta.displayName(Component.text(commit.getName()));
        if (isHead){

        }
        meta.lore(List.of(Component.text("N°"  + count), Component.text("Author: "  + author), Component.text("DateTime: "  + date)));
        head.setItemMeta(meta);
        return head;
    }
}
