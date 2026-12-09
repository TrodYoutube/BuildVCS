package fr.timeo.buildvcs;

import org.bukkit.Location;

public class Selection {

    private Location pos1;
    private Location pos2;

    public Selection(){
        this.pos1 = null;
        this.pos2 = null;
    }

    public void setPos1(Location pos){
        this.pos1 = pos;
    }
    public void setPos2(Location pos){
        this.pos2 = pos;
    }

    public Location getPos1(){
        return this.pos1;
    }
    public Location getPos2(){
        return this.pos2;
    }
}
