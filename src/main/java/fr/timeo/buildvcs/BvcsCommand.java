package fr.timeo.buildvcs;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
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
            commandSourceStack.getSender().sendMessage("Must be a player");
            return ;
        }

        if (args.length == 0){
            Messages.help(player);
            return ;
        }
        if (args[0].equalsIgnoreCase("wand")){
            player.getInventory().addItem(createItem(Material.STICK, "Selection Wand", "Left-click: position 1  ·  Right-click: position 2"));
            Messages.success(player, "You received the selection wand.");
            return ;
        }

        if (args[0].equalsIgnoreCase("commit")){
            if (args.length < 3) {
                Messages.usage(player, "/bvcs commit <repository> <message>");
                return ;
            }
            String commitName = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                Messages.error(player, "Unknown repository '" + args[1] + "'.");
                return ;
            }
            if (commitManager.commit(repository, commitName, player.getUniqueId()) == false) {
                return;
            }
            Messages.send(player, Component.textOfChildren(
                    Component.text("✔ Committed ", NamedTextColor.GREEN),
                    Messages.value("#" + repository.getCommits().size()),
                    Component.text(" to ", NamedTextColor.GREEN),
                    Messages.value(repository.getName()),
                    Component.text(": ", NamedTextColor.GREEN),
                    Component.text(commitName, NamedTextColor.WHITE)));
            return ;
        }

        if (args[0].equalsIgnoreCase("init")){
            if (args.length != 2){
                Messages.usage(player, "/bvcs init <repository>");
                return ;
            }
            Selection selection = selectionManager.get(player.getUniqueId());
            if (selection == null){
                Messages.error(player, "No selection yet. Use /bvcs wand to select an area.");
                return ;
            }
            if (!selection.isValid()){
                Messages.error(player, "Invalid selection: set both positions in the same world (100,000 blocks max).");
                return ;
            }
            if (!repositoryManager.init(args[1], selection)){
                Messages.error(player, "Repository '" + args[1] + "' already exists.");
                return ;
            }
            Messages.send(player, Component.textOfChildren(
                    Component.text("✔ Repository ", NamedTextColor.GREEN),
                    Messages.value(args[1]),
                    Component.text(" created. ", NamedTextColor.GREEN)));
            return ;
        }

        if (args[0].equalsIgnoreCase("diff")){
            if (args.length != 2){
                Messages.usage(player, "/bvcs diff <repository>");
                return ;
            }
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                Messages.error(player, "Unknown repository '" + args[1] + "'.");
                return ;
            }
            Commit lastcommit = repository.getHeadCommit();
            if (lastcommit == null){
                Messages.error(player, "No commits yet in '" + args[1] + "'.");
                return ;
            }
            DiffResult diffResult = commitManager.diff(lastcommit);
            ghostRenderer.show(player, diffResult);
            int added = diffResult.getAdded().size();
            int removed = diffResult.getRemoved().size();
            int modified = diffResult.getModified().size();
            if (diffResult.getTotal() == 0){
                Messages.success(player, "No changes since HEAD (#" + (repository.getHead() + 1) + ").");
            }
            else {
                Messages.send(player, Component.textOfChildren(
                        Messages.text("Changes since HEAD "),
                        Messages.value("#" + (repository.getHead() + 1)),
                        Messages.text(":  "),
                        Component.text("+" + added + " added", NamedTextColor.GREEN),
                        Messages.text("  "),
                        Component.text("-" + removed + " removed", NamedTextColor.RED),
                        Messages.text("  "),
                        Component.text("~" + modified + " modified", NamedTextColor.YELLOW)));
                Messages.send(player, Component.textOfChildren(
                        Messages.text("Ghosts are shown in the world. Hide them with "),
                        Messages.command("/bvcs clear"),
                        Messages.text(".")));
            }
            return ;
        }

        if (args[0].equalsIgnoreCase("clear")){
            ghostRenderer.clear(player);
            Messages.success(player, "Diff ghosts cleared.");
            return ;
        }

        if (args[0].equalsIgnoreCase("log")){
            if (args.length != 2){
                Messages.usage(player, "/bvcs log <repository>");
                return ;
            }
            Repository repository = repositoryManager.getRepository(args[1]);
            if (repository == null){
                Messages.error(player, "Unknown repository '" + args[1] + "'.");
                return ;
            }
            int head = repository.getHead();
            if (head == -1){
                Messages.error(player, "No commits yet in '" + args[1] + "'.");
                return ;
            }
            player.openInventory(new MenuHolder(repository, 0).getInventory());
            return ;
        }

        Messages.help(player);
        return ;
    }

    private ItemStack createItem(Material material, String name, String label){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null){
            meta.displayName(Component.text(name, NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text(label, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
            meta.getPersistentDataContainer().set(new NamespacedKey(this.plugin, "wand"), PersistentDataType.BOOLEAN, true);
            item.setItemMeta(meta);
        }
        return item;
    }
}
