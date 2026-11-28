package com.citybuilder;
public class Tile {
    public enum Terrain { GRASS, WATER, FOREST, ROCK }
    public final int gx, gy;
    public Terrain terrain;
    public Building building;
    public boolean unlocked;
    public Tile(int gx, int gy, Terrain terrain, boolean unlocked) {
        this.gx = gx; this.gy = gy; this.terrain = terrain; this.unlocked = unlocked;
    }
    public boolean canBuild(BuildingType bt) {
        if (!unlocked || building != null) return false;
        return bt.waterOnly ? terrain == Terrain.WATER : terrain == Terrain.GRASS;
    }
}
