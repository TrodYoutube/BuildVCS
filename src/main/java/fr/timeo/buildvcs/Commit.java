package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class Commit {
    private final String name;
    private final Instant datetime;
    private final UUID author;
    private final Map<Location, BlockData> blocks;

    public Commit(String name, UUID author, Instant datetime, Map<Location,BlockData> blocks){
        this.name = name;
        this.author = author;
        this.datetime = datetime;
        this.blocks = blocks;
    }

    public String getName(){
        return this.name;
    }
    public Instant getTime(){
        return this.datetime;
    }
    public UUID getAuthor(){
        return this.author;
    }
    public Map<Location, BlockData> getBlocks(){
        return this.blocks;
    }
}
