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

    public boolean isValid(){

        if (getPos1() == null || getPos2() == null){
            return false;
        }
        if (getPos1().getWorld() != getPos2().getWorld()) {
            return false;
        }


        Location pos1 = getPos1();
        Location pos2 = getPos2();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        if (((long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1)) > 100000){
            return false;
        }
        return true;
    }
}
