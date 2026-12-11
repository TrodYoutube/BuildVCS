package fr.timeo.buildvcs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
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
import java.util.ArrayList;
import java.util.List;

public class MenuHolder implements InventoryHolder {

    private final Inventory inventory;
    private final Repository repository;
    private final int page;

    public MenuHolder(Repository repository, int page){
        this.page = page;
        this.repository = repository;
        this.inventory = Bukkit.createInventory(this, 54, Component.text("Log: " + repository.getName() + " (" + page + "/" + ((repository.getCommits().size() + 44) / 45) + ")"));
        List<Commit> commits = repository.getCommits();
        if (page > 0){
            inventory.setItem(45, createItem(Material.FEATHER, "Previous", null));
        }
        if ((page + 1) * 45 < commits.size()){
            inventory.setItem(53, createItem(Material.FEATHER, "Next", null));
        }
        inventory.setItem(49, createItem(Material.RED_DYE, "Exit", null));
        for (int x = 0; x <= 44; x++){
            int position = page * 45 + x;
            int count = commits.size() - position;
            if (position >= commits.size()){
                return ;
            }
            inventory.setItem(x, createHead(commits.get(commits.size() - 1 - position), count, repository.getHead() == commits.size() - 1 - position));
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
        List<Component> components = new ArrayList<>();
        components.add(Component.text("N°"  + count, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        components.add(Component.text("Author: "  + author, NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false));
        components.add(Component.text("DateTime: "  + date, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        if (isHead){
            components.add(Component.text("★ Head ★", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
            meta.setEnchantmentGlintOverride(true);
        }
        meta.lore(components);
        head.setItemMeta(meta);
        return head;
    }

    public int getPage() {
        return page;
    }

    public Repository getRepository() {
        return repository;
    }
}
