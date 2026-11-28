package com.citybuilder;
public class Building {
    public final BuildingType type;
    public int level;
    public final int gx, gy;
    public boolean onFire = false;
    public double fireProgress = 0;

    public Building(BuildingType type, int gx, int gy) { this.type = type; this.gx = gx; this.gy = gy; this.level = 1; }
    public int getUpgradeGold() { return type == BuildingType.TOWN_HALL ? (int)(250 * Math.pow(1.6, level - 1)) : (int)(type.costGold * Math.pow(1.45, level)); }
    public int getUpgradeWood() { return type == BuildingType.TOWN_HALL ? (int)(150 * Math.pow(1.5, level - 1)) : (int)(type.costWood * Math.pow(1.4, level)); }
    public int getUpgradeStone() { return type == BuildingType.TOWN_HALL ? (int)(150 * Math.pow(1.5, level - 1)) : (int)(type.costStone * Math.pow(1.4, level)); }
    public int getUpgradeOil() { return (type == BuildingType.TOWN_HALL && level >= 3) ? (int)(40 * Math.pow(1.4, level - 3)) : (int)(type.costOil * Math.pow(1.35, level)); }
    public int getVisualHeight() {
        int base = switch (type) {
            case PARK -> 6; case FARM -> 10; case WATCHTOWER, OIL_RIG -> 48; case OIL_PUMP -> 24;
            case TOWN_HALL -> 36; case FOUNDER_STATUE, GRAND_LIBRARY -> 44; case WINDMILL -> 42; default -> 26;
        };
        return base + (level - 1) * 4;
    }
}
