package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.time.Instant;
import java.util.*;

public class CommitManager {
    private final List<Commit> commits = new ArrayList<>();


    public boolean commit(Selection selection, String name, UUID author){

        if (selection.getPos1() == null || selection.getPos2() == null){
            return false;
        }
        if (selection.getPos1().getWorld() != selection.getPos2().getWorld()) {
            return false;
        }
        Location pos1 = selection.getPos1();
        Location pos2 = selection.getPos2();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        if (((long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1)) > 100000){
            return false;
        }

        Map<Location, BlockData> blocks = new HashMap<>();
        World world = selection.getPos1().getWorld();
        for (int x = minX; x <= maxX; x++){
            for (int y = minY; y <= maxY; y++){
                for (int z = minZ; z <= maxZ; z++){
                    Location location = new Location(world, x, y, z);
                    blocks.put(location, world.getBlockData(x, y, z));
                }
            }
        }
        commits.add(new Commit(name, author, Instant.now(), blocks));
        return true;
    }
    public Commit getLastCommit(){
        if (commits.isEmpty()){
            return null;
        }
        return commits.getLast();
    }

    public DiffResult diff(Commit commit){
        Map<Location, BlockData> blocks = commit.getBlocks();
        int modified = 0;
        int added = 0;
        int removed = 0;
        for (Map.Entry<Location, BlockData> entry : blocks.entrySet()){
            Location location = entry.getKey();
            BlockData before = entry.getValue();
            if (!(location.getBlock().getBlockData().equals(before))){
                if (location.getBlock().getBlockData().getMaterial().isAir()){
                    removed++;
                }
                else if (before.getMaterial().isAir()){
                    added++;
                }
                else {
                    modified++;
                }
            }
        }
        return new DiffResult(added, removed, modified);
    }

}
