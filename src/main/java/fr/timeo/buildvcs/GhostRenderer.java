package fr.timeo.buildvcs;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GhostRenderer {

    private final List<BlockDisplay> blockDisplayList = new ArrayList<>();

    public void show(DiffResult diffResult){

        Transformation transformation = new Transformation(
                new Vector3f(-0.01f, -0.01f, -0.01f),
                new Quaternionf(),
                new Vector3f(1.02f, 1.02f, 1.02f),
                new Quaternionf()
        );

        this.clear();
        for (Map.Entry<Location, BlockData> entry : diffResult.getModified().entrySet()){
            Location location = entry.getKey();
            BlockData blockData = entry.getValue();
            World world = location.getWorld();
            BlockDisplay blockDisplay = world.spawn(location, BlockDisplay.class);
            blockDisplay.setBlock(blockData);
            blockDisplay.setGlowing(true);
            blockDisplay.setGlowColorOverride(Color.YELLOW);
            blockDisplay.setPersistent(false);
            blockDisplay.setTransformation(transformation);
            blockDisplayList.add(blockDisplay);
        }
        for (Map.Entry<Location, BlockData> entry : diffResult.getRemoved().entrySet()){
            Location location = entry.getKey();
            BlockData blockData = entry.getValue();
            World world = location.getWorld();
            BlockDisplay blockDisplay = world.spawn(location, BlockDisplay.class);
            blockDisplay.setBlock(blockData);
            blockDisplay.setGlowing(true);
            blockDisplay.setGlowColorOverride(Color.RED);
            blockDisplay.setPersistent(false);
            blockDisplayList.add(blockDisplay);
        }
        for (Map.Entry<Location, BlockData> entry : diffResult.getAdded().entrySet()){
            Location location = entry.getKey();
            BlockData blockData = entry.getValue();
            World world = location.getWorld();
            BlockDisplay blockDisplay = world.spawn(location, BlockDisplay.class);
            blockDisplay.setBlock(blockData);
            blockDisplay.setGlowing(true);
            blockDisplay.setGlowColorOverride(Color.GREEN);
            blockDisplay.setPersistent(false);
            blockDisplayList.add(blockDisplay);
        }
    }

    public void clear(){
        for (BlockDisplay blockDisplay : blockDisplayList){
            blockDisplay.remove();
        }
        blockDisplayList.clear();
        return ;
    }
}
