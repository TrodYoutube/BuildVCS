package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class Repository {
    private final String name;
    private final World world;
    private final List<Commit> commits = new ArrayList<>();
    private int head = -1;

    private final int minX;
    private final int minY;
    private final int minZ;
    private final int maxX;
    private final int maxY;
    private final int maxZ;

    public Repository(String name, Selection selection) {
        this.world = selection.getPos1().getWorld();
        this.name = name;
        Location pos1 = selection.getPos1();
        Location pos2 = selection.getPos2();
        this.minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        this.maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        this.minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        this.maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        this.minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        this.maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());
    }
    public int getMinX() {
        return minX;
    }

    public int getHead() {
        return head;
    }

    public Commit getHeadCommit() {
        if (getHead() == -1){
            return null;
        }
        return commits.get(head);
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getMaxZ() {
        return maxZ;
    }

    public int getMinY() {
        return minY;
    }

    public int getMinZ() {
        return minZ;
    }

    public World getWorld() {
        return world;
    }

    public void setHead(int head) {
        this.head = head;
    }

    public List<Commit> getCommits() {
        return commits;
    }

    public String getName() {
        return name;
    }

}
