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
import java.util.Locale;

public class MenuHolder implements InventoryHolder {

    private final Inventory inventory;
    private final Repository repository;
    private final int page;

    public MenuHolder(Repository repository, int page){
        this.page = page;
        this.repository = repository;
        int pages = (repository.getCommits().size() + 44) / 45;
        this.inventory = Bukkit.createInventory(this, 54, Component.textOfChildren(
                Component.text("History · ", NamedTextColor.DARK_GRAY),
                Component.text(repository.getName(), NamedTextColor.DARK_AQUA),
                Component.text("  (" + (page + 1) + "/" + pages + ")", NamedTextColor.GRAY)));
        List<Commit> commits = repository.getCommits();
        if (page > 0){
            inventory.setItem(45, createItem(Material.ARROW, Component.text("← Previous page", NamedTextColor.YELLOW), "Page " + page + "/" + pages));
        }
        if ((page + 1) * 45 < commits.size()){
            inventory.setItem(53, createItem(Material.ARROW, Component.text("Next page →", NamedTextColor.YELLOW), "Page " + (page + 2) + "/" + pages));
        }
        inventory.setItem(49, createItem(Material.BARRIER, Component.text("Close", NamedTextColor.RED), null));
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

    private ItemStack createItem(Material material, Component name, String label){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null){
            meta.displayName(name.decoration(TextDecoration.ITALIC, false));
            if (label != null){
                meta.lore(List.of(Component.text(label, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createHead(Commit commit, int count, boolean isHead){
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm", Locale.ENGLISH).withZone(ZoneId.systemDefault());
        String date = formatter.format(commit.getTime());
        String author = Bukkit.getOfflinePlayer(commit.getAuthor()).getName();
        if (author == null){
            author = "Unknown";
        }
        meta.setOwningPlayer(Bukkit.getOfflinePlayer(commit.getAuthor()));
        meta.displayName(Component.text(commit.getName(), NamedTextColor.WHITE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        List<Component> components = new ArrayList<>();
        components.add(loreLine("Commit  ", "#" + count, NamedTextColor.AQUA));
        components.add(loreLine("Author  ", author, NamedTextColor.WHITE));
        components.add(loreLine("Date    ", date, NamedTextColor.WHITE));
        if (isHead){
            components.add(Component.empty());
            components.add(Component.textOfChildren(
                    Component.text("★ HEAD", NamedTextColor.GOLD, TextDecoration.BOLD),
                    Component.text("  current version", NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, false));
            meta.setEnchantmentGlintOverride(true);
        }
        meta.lore(components);
        head.setItemMeta(meta);
        return head;
    }

    private Component loreLine(String label, String value, NamedTextColor color){
        return Component.textOfChildren(
                Component.text(label, NamedTextColor.DARK_GRAY),
                Component.text(value, color)).decoration(TextDecoration.ITALIC, false);
    }

    public int getPage() {
        return page;
    }

    public Repository getRepository() {
        return repository;
    }
}
