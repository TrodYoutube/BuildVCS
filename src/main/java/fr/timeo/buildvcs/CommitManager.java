package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.time.Instant;
import java.util.*;

public class CommitManager {
    public boolean commit(Repository repository, String name, UUID author){
        Map<Location, BlockData> blocks = new HashMap<>();
        World world = repository.getWorld();
        for (int x = repository.getMinX(); x <= repository.getMaxX(); x++){
            for (int y = repository.getMinY(); y <= repository.getMaxY(); y++){
                for (int z = repository.getMinZ(); z <= repository.getMaxZ(); z++){
                    Location location = new Location(world, x, y, z);
                    blocks.put(location, world.getBlockData(x, y, z));
                }
            }
        }
        List<Commit> commits = repository.getCommits();
        commits.add(new Commit(name, author, Instant.now(), blocks));
        repository.setHead(commits.size() - 1);
        return true;
    }

    public DiffResult diff(Commit commit){
        Map<Location, BlockData> blocks = commit.getBlocks();
        Map<Location,BlockData> modified = new HashMap<>();
        Map<Location,BlockData> added = new HashMap<>();
        Map<Location,BlockData> removed = new HashMap<>();
        for (Map.Entry<Location, BlockData> entry : blocks.entrySet()){
            Location location = entry.getKey();
            BlockData before = entry.getValue();
            if (!(location.getBlock().getBlockData().equals(before))){
                if (location.getBlock().getBlockData().getMaterial().isAir()){
                    removed.put(location, before);
                }
                else if (before.getMaterial().isAir()){
                    added.put(location, location.getBlock().getBlockData());
                }
                else {
                    modified.put(location, before);
                }
            }
        }
        return new DiffResult(added, removed, modified);
    }
}
