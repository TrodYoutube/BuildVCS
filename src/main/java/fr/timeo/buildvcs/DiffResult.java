package fr.timeo.buildvcs;

public class DiffResult {
    private final int added;
    private final int removed;
    private final int modified;

    public DiffResult(int added, int removed, int modified){
        this.added = added;
        this.removed = removed;
        this.modified = modified;
    }

    public int getAdded(){
        return this.added;
    }
    public int getRemoved() {
        return this.removed;
    }
    public int getModified() {
        return modified;
    }
}
