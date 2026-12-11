package fr.timeo.buildvcs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

public final class Messages {

    private static final Component PREFIX = Component.textOfChildren(
            Component.text("BuildVCS", NamedTextColor.AQUA, TextDecoration.BOLD),
            Component.text(" » ", NamedTextColor.DARK_GRAY));

    private Messages(){
    }

    public static void send(Player player, Component message){
        player.sendMessage(Component.textOfChildren(PREFIX, message));
    }

    public static void success(Player player, String message){
        send(player, Component.text("✔ " + message, NamedTextColor.GREEN));
    }

    public static void error(Player player, String message){
        send(player, Component.text("✖ " + message, NamedTextColor.RED));
    }

    public static void usage(Player player, String usage){
        send(player, Component.textOfChildren(text("Usage: "), command(usage)));
    }

    public static Component text(String text){
        return Component.text(text, NamedTextColor.GRAY);
    }

    public static Component value(String value){
        return Component.text(value, NamedTextColor.AQUA);
    }

    public static Component command(String command){
        return Component.text(command, NamedTextColor.YELLOW);
    }

    public static void help(Player player){
        player.sendMessage(Component.textOfChildren(PREFIX, Component.text("Commands", NamedTextColor.WHITE, TextDecoration.BOLD)));
        helpLine(player, "/bvcs wand", "get the selection wand");
        helpLine(player, "/bvcs init <repository>", "create a repository from your selection");
        helpLine(player, "/bvcs commit <repository> <message>", "save a snapshot of the build");
        helpLine(player, "/bvcs diff <repository>", "show what changed since HEAD");
        helpLine(player, "/bvcs clear", "hide the diff ghosts");
        helpLine(player, "/bvcs log <repository>", "browse the history");
    }

    private static void helpLine(Player player, String command, String description){
        String suggestion = command.split(" <")[0] + " ";
        player.sendMessage(Component.textOfChildren(
                        Component.text("  ▪ ", NamedTextColor.DARK_GRAY),
                        command(command),
                        text(" — " + description))
                .clickEvent(ClickEvent.suggestCommand(suggestion))
                .hoverEvent(HoverEvent.showText(text("Click to type ").append(command(suggestion.trim())))));
    }
}
