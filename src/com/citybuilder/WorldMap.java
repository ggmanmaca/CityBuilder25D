package com.citybuilder;
import java.awt.Color;
import java.util.*;
public class WorldMap {
    public static final int SIZE = 40;
    public final Tile[][] tiles = new Tile[SIZE][SIZE];
    public final ResourceManager res = new ResourceManager();
    public final List<FloatingText> floatingTexts = new ArrayList<>();
    public int unlockedRadius = 6, expansionCost = 350;
    public double dayTimer = 0;
    public int day = 1, month = 1, year = 1;
    public String lastEventMessage = "Добро пожаловать в " + Version.TITLE + "! Вкладка «ЭКСТРЕННЫЕ СЛУЖБЫ» открыта.";

    public WorldMap() {
        Random rnd = new Random(108); int c = SIZE / 2;
        double[][] lakes = {{c-4,c+4,2.6},{c+8,c-6,3.8},{c-11,c-9,4.5},{c+12,c+11,5.2},{c-13,c+12,4.2},{c+14,c-14,4.8}};
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            boolean unl = Math.abs(x - c) <= unlockedRadius && Math.abs(y - c) <= unlockedRadius;
            Tile.Terrain t = Tile.Terrain.GRASS; double d = Math.hypot(x - c, y - c); boolean lake = false;
            for (double[] l : lakes) if (Math.hypot(x - l.clone()[0], y - l.clone()[1]) <= l.clone()[2] + (rnd.nextDouble() * 0.8 - 0.4)) lake = true;
            if (d > 2.2) { if (lake) t = Tile.Terrain.WATER; else { int r = rnd.nextInt(100); if (r < 20) t = Tile.Terrain.FOREST; else if (r < 31) t = Tile.Terrain.ROCK; } }
            tiles[x][y] = new Tile(x, y, t, unl);
        }
        tiles[c][c].terrain = Tile.Terrain.GRASS; tiles[c][c].building = new Building(BuildingType.TOWN_HALL, c, c);
    }

    public int getTownHallLevel() {
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++)
            if (tiles[x][y].building != null && tiles[x][y].building.type == BuildingType.TOWN_HALL) return tiles[x][y].building.level;
        return 1;
    }

    public boolean expandTerritory() {
        if (unlockedRadius >= SIZE / 2 - 1) { lastEventMessage = "Вся карта (40x40) уже открыта!"; return false; }
        int req = Math.max(1, (unlockedRadius - 4) / 2 + 1);
        if (getTownHallLevel() < req) { lastEventMessage = "Улучшите Мэрию до уровня " + req + "!"; return false; }
        if (res.gold < expansionCost) { lastEventMessage = "Нужно " + expansionCost + " золота!"; return false; }
        res.gold -= expansionCost; unlockedRadius += 2; expansionCost = (int)(expansionCost * 1.45); int c = SIZE / 2;
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) if (Math.abs(x - c) <= unlockedRadius && Math.abs(y - c) <= unlockedRadius) tiles[x][y].unlocked = true;
        floatingTexts.add(new FloatingText("Территория расширена!", c, c, new Color(100, 255, 140))); lastEventMessage = "Границы города расширены!"; return true;
    }

    public boolean clearObstacle(Tile tile) {
        if (!tile.unlocked) { lastEventMessage = "Эта земля за границей города!"; return false; }
        if (tile.terrain == Tile.Terrain.FOREST && res.gold >= 10) { res.gold -= 10; res.wood += 35; tile.terrain = Tile.Terrain.GRASS; floatingTexts.add(new FloatingText("+35 Дерева", tile.gx, tile.gy, new Color(130, 230, 100))); return true; }
        else if (tile.terrain == Tile.Terrain.ROCK && res.gold >= 15) { res.gold -= 15; res.stone += 30; tile.terrain = Tile.Terrain.GRASS; floatingTexts.add(new FloatingText("+30 Камня", tile.gx, tile.gy, new Color(200, 210, 220))); return true; }
        lastEventMessage = "Не хватает золота!"; return false;
    }

    public void tick(double dt) {
        double g = 2.0, w = 0, s = 0, f = 0, o = 0, sci = 0, storage = 1200, mult = 1.0, sciMult = 1.0;
        int popCap = 20, happy = 75, army = 5, firePower = 0, rescuePower = 0;
        List<Building> all = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            Building b = tiles[x][y].building; if (b == null) continue; all.add(b); if (b.onFire) continue; int lv = b.level;
            switch (b.type) {
                case TOWN_HALL -> { g += 4.5 * lv; popCap += 15 * lv; }
                case HUT -> { g += 2.5 * lv; popCap += 12 * lv; }
                case TAVERN -> { g += 5 * lv; happy += 6 * lv; }
                case CLINIC -> { happy += 5 * lv; popCap += 6 * lv; }
                case HOSPITAL -> { happy += 10 * lv; popCap += 14 * lv; }
                case FIRE_STATION -> { firePower += 12 * lv; happy += 3 * lv; }
                case POLICE_STATION -> { g += 4 * lv; happy += 7 * lv; }
                case RESCUE_SERVICE -> { rescuePower += 15 * lv; happy += 5 * lv; }
                case SAWMILL -> w += 4.5 * lv;
                case MINE -> s += 4.0 * lv;
                case OIL_PUMP -> { o += 2.8 * lv; g += 3.0 * lv; }
                case OIL_RIG -> { o += 6.5 * lv; g += 12.0 * lv; }
                case FARM -> f += 5.0 * lv;
                case WINDMILL -> f += 7.5 * lv;
                case GOLD_MINE -> g += 9.0 * lv;
                case FACTORY -> { g += 15.0 * lv; o -= 1.0 * lv; }
                case POWER_PLANT -> { mult += 0.12 * lv; o -= 1.2 * lv; }
                case WAREHOUSE -> storage += 600 * lv;
                case MARKET -> g += 8.0 * lv;
                case BARRACKS -> army += 15 * lv;
                case ARCHERY -> army += 12 * lv;
                case BLACKSMITH -> army += 18 * lv;
                case WATCHTOWER -> army += 10 * lv;
                case ACADEMY -> sci += 3.5 * lv;
                case PARK -> happy += 7 * lv;
                case FOUNDER_STATUE -> mult += 0.25;
                case GRAND_LIBRARY -> sciMult += 0.50;
            }
        }
        dayTimer += dt;
        if (dayTimer >= 1.5) {
            dayTimer -= 1.5; day++;
            if (day > 30) {
                day = 1; month++; if (month > 12) { month = 1; year++; }
                if (all.size() > 1 && Math.random() < 0.65) {
                    Building t = all.get(new Random().nextInt(all.size()));
                    if (t.type != BuildingType.TOWN_HALL && t.type != BuildingType.FIRE_STATION && !t.onFire) {
                        t.onFire = true; t.fireProgress = 15.0;
                        lastEventMessage = String.format("[01.%02d.%04d] ПОЖАР в здании «%s»!", month, year, t.type.getTitle());
                        floatingTexts.add(new FloatingText("ПОЖАР!", t.gx, t.gy, Color.RED));
                    }
                } else lastEventMessage = String.format("[01.%02d.%04d] Новый месяц прошёл без пожаров.", month, year);
            }
        }
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            Building b = tiles[x][y].building;
            if (b != null && b.onFire) {
                if (firePower + rescuePower > 0) {
                    b.fireProgress -= (firePower * 0.9 + rescuePower * 1.1) * dt;
                    if (b.fireProgress <= 0) { b.onFire = false; b.fireProgress = 0; floatingTexts.add(new FloatingText("Потушено!", b.gx, b.gy, Color.CYAN)); }
                } else {
                    b.fireProgress += 3.5 * dt;
                    if (b.fireProgress >= 100) { tiles[x][y].building = null; floatingTexts.add(new FloatingText("СГОРЕЛО!", x, y, Color.ORANGE)); }
                }
            }
        }
        f -= res.population * 0.18; if (res.food <= 0) happy -= 25; happy = Math.max(10, Math.min(100, happy));
        double hm = 0.5 + (happy / 100.0) * 0.7;
        res.goldRate = g * mult * hm; res.woodRate = w * mult * hm; res.stoneRate = s * mult * hm;
        res.foodRate = f * mult; res.oilRate = o * mult; res.scienceRate = sci * sciMult * hm;
        res.maxPopulation = popCap; res.happiness = happy; res.armyPower = army; res.storageLimit = storage;
        res.gold += res.goldRate * dt; res.wood += res.woodRate * dt; res.stone += res.stoneRate * dt;
        res.food += res.foodRate * dt; res.oil += res.oilRate * dt; res.science += res.scienceRate * dt;
        if (res.food > 10 && res.population < res.maxPopulation && Math.random() < 0.03) res.population++;
        res.clampResources(); floatingTexts.removeIf(ft -> !ft.update());
    }
}
