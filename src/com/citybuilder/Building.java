package com.citybuilder;
public class Building {
    public final BuildingType type;
    public int level = 1;
    public final int gx, gy;
    public boolean onFire = false;
    public double fireProgress = 0, buildProgress = 0;
    private final long placed = System.currentTimeMillis();
    public Building(BuildingType t, int x, int y, boolean inst) { type=t; gx=x; gy=y; if(inst) buildProgress=9999; }
    public boolean isBuilt() { return buildProgress >= type.buildTime || (System.currentTimeMillis() - placed) >= type.buildTime * 1000L; }
    public int getBuildPercent() { return isBuilt() ? 100 : (int)Math.min(99, ((System.currentTimeMillis() - placed) * 100L) / Math.max(1L, type.buildTime * 1000L)); }
    public int getUpgradeGold() { return type == BuildingType.TOWN_HALL ? (int)(250 * Math.pow(1.6, level - 1)) : (int)(type.costGold * Math.pow(1.45, level)); }
    public int getUpgradeWood() { return type == BuildingType.TOWN_HALL ? (int)(150 * Math.pow(1.5, level - 1)) : (int)(type.costWood * Math.pow(1.4, level)); }
    public int getUpgradeStone() { return type == BuildingType.TOWN_HALL ? (int)(150 * Math.pow(1.5, level - 1)) : (int)(type.costStone * Math.pow(1.4, level)); }
    public int getUpgradeOil() { return (type == BuildingType.TOWN_HALL && level >= 3) ? (int)(40 * Math.pow(1.4, level - 3)) : (int)(type.costOil * Math.pow(1.35, level)); }
    public int getVisualHeight() { return (type == BuildingType.PARK ? 6 : type == BuildingType.FARM ? 10 : type == BuildingType.TOWN_HALL ? 36 : 26) + (level - 1) * 4; }
}
