package fr.timeo.buildvcs;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class BvcsCommand implements BasicCommand {

    private final BuildVCS plugin;
    private final SelectionManager selectionManager;
    private final CommitManager commitManager;

    public BvcsCommand(BuildVCS plugin, SelectionManager selectionManager, CommitManager commitManager){
        this.plugin = plugin;
        this.selectionManager = selectionManager;
        this.commitManager = commitManager;
    }
    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) throws CommandSyntaxException {
        if (!(commandSourceStack.getSender() instanceof Player player)){
            return ;
        }
        if (args.length == 0){
            player.sendMessage(Component.text("Usage: /bvcs [wand | commit] [name commit]"));
            return ;
        }
        if (args[0].equalsIgnoreCase("wand")){
            player.getInventory().addItem(createItem(Material.STICK, "wand", "Select your area with left and right click"));
            return ;
        }
        if (args[0].equalsIgnoreCase("commit")){
            if (args.length == 2){
                if (selectionManager.get(player.getUniqueId()) == null){
                    player.sendMessage(Component.text("No selection to commit"));
                    return ;
                }
                if (commitManager.commit(selectionManager.get(player.getUniqueId()), args[1], player.getUniqueId()) == false) {
                    player.sendMessage(Component.text("Incomplete Selection or 2 different world or too much bigger"));
                    return;
                }
                player.sendMessage(Component.text("Commit Updated: " + args[1]));
            }
            else {
                player.sendMessage(Component.text("You need to specified the commit's name"));
            }
            return ;
        }

        if (args[0].equalsIgnoreCase("diff")){
            Commit lastcommit = commitManager.getLastCommit();
            if (lastcommit == null){
                player.sendMessage(Component.text("No commit for now"));
                return ;
            }
            DiffResult diffResult = commitManager.diff(lastcommit);
            player.sendMessage(Component.text("+" + diffResult.getAdded() + " added, -" + diffResult.getRemoved() + " removed, " + diffResult.getModified() + " modified"));
        }

    }

    private ItemStack createItem(Material material, String name, String label){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null){
            meta.displayName(Component.text(name));
            meta.lore(List.of(Component.text(label)));
            meta.getPersistentDataContainer().set(new NamespacedKey(this.plugin, "wand"), PersistentDataType.BOOLEAN, true);
            item.setItemMeta(meta);
        }
        return item;
    }
}
