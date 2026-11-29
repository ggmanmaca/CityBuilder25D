package com.citybuilder;
import java.awt.Color; import java.util.*;
public class WorldMap {
    public static final int SIZE = 40;
    public final Tile[][] tiles = new Tile[SIZE][SIZE];
    public final ResourceManager res = new ResourceManager();
    public final List<FloatingText> floatingTexts = new ArrayList<>();
    public final AchievementsAndLog achievements = new AchievementsAndLog();
    public final SkinManager skinManager = new SkinManager();
    public int unlockedRadius = 6, expansionCost = 350, departedCitizens = 0, day = 1, month = 1, year = 1;
    public double secTimer = 0, goldTimer = 0, gemTimer = 0, dayTimer = 0, marketTimer = 0;
    public int pWood = 120, pStone = 150, pFood = 90, pOil = 260;
    public String lastEventMessage = "Ready!";
    public WorldMap() {
        Random rnd = new Random(108); int c = SIZE / 2;
        double[][] lakes = {{c-4,c+4,2.6},{c+8,c-6,3.8},{c-11,c-9,4.5},{c+12,c+11,5.2},{c-13,c+12,4.2},{c+14,c-14,4.8}};
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            boolean unl = Math.abs(x - c) <= unlockedRadius && Math.abs(y - c) <= unlockedRadius;
            Tile.Terrain t = Tile.Terrain.GRASS; double d = Math.hypot(x - c, y - c); boolean lake = false;
            for (double[] l : lakes) { double lx=java.lang.reflect.Array.getDouble(l,0), ly=java.lang.reflect.Array.getDouble(l,1), lr=java.lang.reflect.Array.getDouble(l,2); if (Math.hypot(x-lx,y-ly) <= lr+(rnd.nextDouble()*0.8-0.4)) lake=true; }
            if (d > 2.2) { if (lake) t = Tile.Terrain.WATER; else { int r = rnd.nextInt(100); if (r < 20) t = Tile.Terrain.FOREST; else if (r < 31) t = Tile.Terrain.ROCK; } }
            tiles[x][y] = new Tile(x, y, t, unl);
        }
        tiles[c][c].terrain = Tile.Terrain.GRASS; tiles[c][c].building = new Building(BuildingType.TOWN_HALL, c, c, true);
    }
    public int getTownHallLevel() { for(int x=0;x<SIZE;x++) for(int y=0;y<SIZE;y++) if(tiles[x][y].building!=null && tiles[x][y].building.type==BuildingType.TOWN_HALL) return tiles[x][y].building.level; return 1; }
    public boolean expandTerritory() {
        if (unlockedRadius >= SIZE/2-1 || res.gold < expansionCost) return false;
        res.gold -= expansionCost; unlockedRadius += 2; expansionCost = (int)(expansionCost * 1.45); int c = SIZE/2;
        for(int x=0;x<SIZE;x++) for(int y=0;y<SIZE;y++) if(Math.abs(x-c)<=unlockedRadius && Math.abs(y-c)<=unlockedRadius) tiles[x][y].unlocked = true;
        achievements.unlock("EXPAND", this); return true;
    }
    public boolean clearObstacle(Tile t) {
        if (!t.unlocked) return false;
        if (t.terrain == Tile.Terrain.FOREST && res.gold >= 10) { res.gold -= 10; res.wood += 35; t.terrain = Tile.Terrain.GRASS; return true; }
        if (t.terrain == Tile.Terrain.ROCK && res.gold >= 15) { res.gold -= 15; res.stone += 30; t.terrain = Tile.Terrain.GRASS; return true; }
        return false;
    }
    public void tick(double dt) {
        double g=2.0, w=0, s=0, f=0, o=0, cap=1200, mult=1.0; int popCap=20, happy=75, fireP=0, fires=0;
        List<Building> all = new ArrayList<>();
        for (int x=0; x<SIZE; x++) for (int y=0; y<SIZE; y++) {
            Building b = tiles[x][y].building; if (b == null || !b.isBuilt()) continue;
            all.add(b); if (b.onFire) { fires++; continue; }
            double rate4 = 1.0 + (b.level - 1);
            switch (b.type) {
                case TOWN_HALL -> { g += 4.5 + (b.level - 1) * 4.0; popCap += 15 * b.level; }
                case HUT -> popCap += 12 * b.level;
                case TAVERN, PARK -> happy += 6 * b.level;
                case CLINIC, HOSPITAL -> { happy += 8 * b.level; popCap += 10 * b.level; }
                case POLICE_STATION -> happy += 8 * b.level;
                case SAWMILL -> w += rate4;
                case MINE -> s += rate4;
                case FARM, WINDMILL -> f += rate4;
                case MARKET -> { f += 3.5 + (b.level - 1) * 4.0; happy += 4; }
                case OIL_PUMP, OIL_RIG -> o += rate4;
                case GOLD_MINE -> g += 9.0 + (b.level - 1) * 4.0;
                case FACTORY -> { if (res.oil >= 1.0) { g += 15.0 + (b.level - 1) * 4.0; o -= 1.0; } }
                case POWER_PLANT -> mult += 0.12 * b.level;
                case WAREHOUSE -> cap += 600 * b.level;
                case FOUNDER_STATUE -> mult += 0.25;
                default -> {}
            }
        }
        f -= res.population * 0.18; happy = Math.max(10, Math.min(100, happy - fires * 8 - (res.food <= 0 ? 25 : 0)));
        res.goldRate = g * mult; res.woodRate = w * mult; res.stoneRate = s * mult; res.foodRate = f; res.oilRate = o * mult;
        res.maxPopulation = popCap; res.happiness = happy; res.storageLimit = cap;
        res.gold += res.goldRate * dt; res.wood += res.woodRate * dt; res.stone += res.stoneRate * dt;
        res.food += res.foodRate * dt; res.oil += res.oilRate * dt;
        if (res.food > 5 && happy >= 45 && res.population < res.maxPopulation && Math.random() < 0.08) res.population++;
        else if ((res.food <= 0 || happy < 40 || fires > 0) && res.population > 1 && Math.random() < 0.04) { res.population--; departedCitizens++; }
        gemTimer += dt; if (gemTimer >= 45.0) { gemTimer -= 45.0; res.gems++; lastEventMessage = Lang.t("+1 Изумруд!", "+1 Gem!"); }
        marketTimer += dt; if (marketTimer >= 60.0) { marketTimer -= 60.0; Random mr = new Random(); pWood = 85 + mr.nextInt(80); pStone = 105 + mr.nextInt(90); pFood = 65 + mr.nextInt(60); pOil = 190 + mr.nextInt(140); lastEventMessage = Lang.t("Курсы на Бирже обновились!", "Market rates updated!"); }
        dayTimer += dt; if (dayTimer >= 1.5) { dayTimer -= 1.5; if (++day > 30) { day = 1; if (++month > 12) { month = 1; year++; }
            if (all.size() > 1 && Math.random() < 0.6) { Building t = all.get(new Random().nextInt(all.size())); if (t.type != BuildingType.TOWN_HALL && t.type != BuildingType.FIRE_STATION) { t.onFire = true; t.fireProgress = 15; } } } }
        for (int x=0; x<SIZE; x++) for (int y=0; y<SIZE; y++) {
            Building b = tiles[x][y].building;
            if (b != null && b.onFire) {
                int coveringFire = 0;
                for (Building fs : all) {
                    if (!fs.onFire && (fs.type == BuildingType.FIRE_STATION || fs.type == BuildingType.RESCUE_SERVICE)) {
                        double rad = 4.0 + fs.level;
                        if (Math.hypot(fs.gx - b.gx, fs.gy - b.gy) <= rad) coveringFire++;
                    }
                }
                if (coveringFire > 0) {
                    b.fireProgress -= (100.0 / (4.0 / coveringFire)) * dt;
                    if (b.fireProgress <= 0) { b.onFire = false; b.fireProgress = 0; achievements.unlock("FIRE_SAFE", this); }
                } else {
                    b.fireProgress += 4.0 * dt;
                    if (b.fireProgress >= 100) tiles[x][y].building = null;
                }
            }
        }
        if (res.population >= 100) achievements.unlock("POP_100", this);
        if (res.population >= 500) achievements.unlock("POP_500", this);
        if (res.gold >= 5000) achievements.unlock("GOLD_5K", this);
        res.clampResources(); floatingTexts.removeIf(ft -> !ft.update());
    }
}