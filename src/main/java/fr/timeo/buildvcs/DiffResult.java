package fr.timeo.buildvcs;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;

import java.util.List;
import java.util.Map;

public class DiffResult {
    private final Map<Location, BlockData> added;
    private final Map<Location,BlockData> removed;
    private final Map<Location,BlockData> modified;

    public DiffResult(Map<Location,BlockData> added, Map<Location,BlockData> removed, Map<Location,BlockData> modified){
        this.added = added;
        this.removed = removed;
        this.modified = modified;
    }

    public Map<Location,BlockData> getAdded(){
        return this.added;
    }
    public Map<Location,BlockData> getRemoved() {
        return this.removed;
    }
    public Map<Location,BlockData> getModified() {
        return modified;
    }

    public int getTotal(){
        return (getAdded().size() + getModified().size() + getRemoved().size());
    }
}
