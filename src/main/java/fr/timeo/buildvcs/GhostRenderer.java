package fr.timeo.buildvcs;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;


public class GhostRenderer {

    private final Map<UUID, List<BlockDisplay>> blockDisplayMap = new HashMap<>();
    private final BuildVCS plugin;
    private final Transformation transformation = new Transformation(
            new Vector3f(-0.01f, -0.01f, -0.01f),
            new Quaternionf(),
            new Vector3f(1.02f, 1.02f, 1.02f),
            new Quaternionf()
    );

    public GhostRenderer(BuildVCS plugin){
        this.plugin = plugin;
    }


    public void show(Player player, DiffResult diffResult){
        clear(player);
        List<BlockDisplay> blockDisplayList = new ArrayList<>();
        for (Map.Entry<Location, BlockData> entry : diffResult.getModified().entrySet()){
            spawnGhost(player, blockDisplayList, entry.getKey(), entry.getValue(), Color.YELLOW);
        }
        for (Map.Entry<Location, BlockData> entry : diffResult.getRemoved().entrySet()){
            spawnGhost(player, blockDisplayList, entry.getKey(), entry.getValue(), Color.RED);
        }
        for (Map.Entry<Location, BlockData> entry : diffResult.getAdded().entrySet()){
            spawnGhost(player, blockDisplayList, entry.getKey(), entry.getValue(), Color.GREEN);
        }
        blockDisplayMap.put(player.getUniqueId(), blockDisplayList);
        if (diffResult.getTotal() <= blockDisplayList.size()){
            Messages.error(player, "Too many ghosts to display, could display [2000/" + diffResult.getTotal() + "]");
        }
        return ;
    }

    public void clear(Player player){
        List<BlockDisplay> blockDisplayList = blockDisplayMap.remove(player.getUniqueId());
        if (blockDisplayList == null){
            return ;
        }
        for (BlockDisplay blockDisplay : blockDisplayList){
            blockDisplay.remove();
        }
        return ;
    }

    public void clearAll(){
        for (List<BlockDisplay> list : blockDisplayMap.values()){
            for (BlockDisplay display : list){
                display.remove();
            }
        }
        blockDisplayMap.clear();
        return ;
    }

    private void spawnGhost(Player player, List<BlockDisplay> blockDisplayList, Location location, BlockData blockData, Color color){
        World world = location.getWorld();
        if (blockDisplayList.size() >= 2000){
            return ;
        }
        BlockDisplay blockDisplay = world.spawn(location, BlockDisplay.class, display -> {
            display.setVisibleByDefault(false);
            display.setBlock(blockData);
            display.setGlowColorOverride(color);
            display.setPersistent(false);
            display.setGlowing(true);
            display.setTransformation(transformation);
        });
        blockDisplayList.add(blockDisplay);
        player.showEntity(plugin, blockDisplay);
    }
}
