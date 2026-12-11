package fr.timeo.buildvcs;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.List;

public class BvcsCommand implements BasicCommand {

    private final BuildVCS plugin;
    private final SelectionManager selectionManager;
    private final CommitManager commitManager;
    private final GhostRenderer ghostRenderer;
    private final RepositoryManager repositoryManager;

    public BvcsCommand(BuildVCS plugin, SelectionManager selectionManager, CommitManager commitManager, GhostRenderer ghostRenderer,RepositoryManager repositoryManager){
        this.plugin = plugin;
        this.selectionManager = selectionManager;
        this.commitManager = commitManager;
        this.ghostRenderer = ghostRenderer;
        this.repositoryManager = repositoryManager;
    }
    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) throws CommandSyntaxException {
        if (!(commandSourceStack.getSender() instanceof Player player)){
            return ;
        }
        if (args.length == 0){
            player.sendMessage(Component.text("Usage: /bvcs <wand | commit | init | diff | clear>"));
            return ;
        }

        if (args[0].equalsIgnoreCase("wand")){
            player.getInventory().addItem(createItem(Material.STICK, "wand", "Select your area with left and right click"));
            return ;
        }

        if (args[0].equalsIgnoreCase("commit")){
            if (args.length < 3) {
                player.sendMessage(Component.text("Usage: /bvcs commit <git-name> <commit name>"));
                return ;
            }
            String commitName = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                player.sendMessage(Component.text("Unknown repository"));
                return ;
            }
            if (commitManager.commit(repository, args[2], player.getUniqueId()) == false) {
                return;
            }
            player.sendMessage(Component.text("Commit Updated: " + args[2]));
            return ;
        }

        if (args[0].equalsIgnoreCase("init")){
            if (args.length != 2){
                player.sendMessage(Component.text("Must specified a name"));
                return ;
            }
            Selection selection = selectionManager.get(player.getUniqueId());
            if (selection == null){
                player.sendMessage(Component.text("Error: Invalid selection"));
                return ;
            }
            if (!selection.isValid()){
                player.sendMessage(Component.text("Error: Invalid selection"));
                return ;
            }
            if (!repositoryManager.init(args[1], selection)){
                player.sendMessage(Component.text("Error: Name already used"));
                return ;
            }
            player.sendMessage(Component.text("Init <" + args[1] + "> successfully"));
            return ;
        }

        if (args[0].equalsIgnoreCase("diff")){
            if (args.length != 2){
                player.sendMessage(Component.text("Usage: /bvcs diff [repository]"));
                return ;
            }
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                player.sendMessage(Component.text("Need to specified a created repository"));
                return ;
            }
            Commit lastcommit = repository.getHeadCommit();
            if (lastcommit == null){
                player.sendMessage(Component.text("No commit for now"));
                return ;
            }
            DiffResult diffResult = commitManager.diff(lastcommit);
            ghostRenderer.show(diffResult);
            player.sendMessage(Component.text("+" + diffResult.getAdded().size() + " added, -" + diffResult.getRemoved().size() + " removed, " + diffResult.getModified().size() + " modified"));
        }

        if (args[0].equalsIgnoreCase("clear")){
            ghostRenderer.clear();
        }

        if (args[0].equalsIgnoreCase("log")){
            {
            if (args.length != 2){
                player.sendMessage(Component.text("Usage: /bvcs log <repository>"));
                return ;
            }
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                player.sendMessage(Component.text("Unknown repository"));
                return ;
            }
            List<Commit> commits = repository.getCommits();
            int head = repository.getHead();
            if (head == -1){
                player.sendMessage(Component.text("Empty commits"));
                return ;
            }}

            player.sendMessage(Component.text("All logs has been send"));
            return ;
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
