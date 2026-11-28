package com.citybuilder;
import java.awt.Color;
import java.util.*;

public class WorldMap {
    public static final int SIZE = 40;
    public final Tile[][] tiles = new Tile[SIZE][SIZE];
    public final ResourceManager res = new ResourceManager();
    public final List<FloatingText> floatingTexts = new ArrayList<>();
    public final AchievementsAndLog achievements = new AchievementsAndLog();
    public final SkinManager skinManager = new SkinManager();
    public int unlockedRadius = 6, expansionCost = 350;
    public int departedCitizens = 0; // Счётчик "Улетели: X"
    public double gemTimer = 0, dayTimer = 0, goldPayoutTimer = 0, pendingGold = 0;
    public int day = 1, month = 1, year = 1;
    public String lastEventMessage = Lang.t("Добро пожаловать в " + Version.TITLE + "!", "Welcome to " + Version.TITLE + "!");

    public WorldMap() {
        Random rnd = new Random(108); int c = SIZE / 2;
        double[][] lakes = {{c-4,c+4,2.6},{c+8,c-6,3.8},{c-11,c-9,4.5},{c+12,c+11,5.2},{c-13,c+12,4.2},{c+14,c-14,4.8}};
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            boolean unl = Math.abs(x - c) <= unlockedRadius && Math.abs(y - c) <= unlockedRadius;
            Tile.Terrain t = Tile.Terrain.GRASS; double d = Math.hypot(x - c, y - c); boolean lake = false;
            for (double[] l : lakes) { double lx = java.lang.reflect.Array.getDouble(l,0), ly = java.lang.reflect.Array.getDouble(l,1), lr = java.lang.reflect.Array.getDouble(l,2); if (Math.hypot(x - lx, y - ly) <= lr + (rnd.nextDouble() * 0.8 - 0.4)) lake = true; }
            if (d > 2.2) { if (lake) t = Tile.Terrain.WATER; else { int r = rnd.nextInt(100); if (r < 20) t = Tile.Terrain.FOREST; else if (r < 31) t = Tile.Terrain.ROCK; } }
            tiles[x][y] = new Tile(x, y, t, unl);
        }
        tiles[c][c].terrain = Tile.Terrain.GRASS;
        tiles[c][c].building = new Building(BuildingType.TOWN_HALL, c, c, true);
    }

    public int getTownHallLevel() {
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++)
            if (tiles[x][y].building != null && tiles[x][y].building.type == BuildingType.TOWN_HALL) return tiles[x][y].building.level;
        return 1;
    }

    public boolean expandTerritory() {
        if (unlockedRadius >= SIZE / 2 - 1) { lastEventMessage = Lang.t("Вся карта открыта!", "Full map unlocked!"); return false; }
        int req = Math.max(1, (unlockedRadius - 4) / 2 + 1);
        if (getTownHallLevel() < req) { lastEventMessage = Lang.t("Улучшите Мэрию до ур. ", "Upgrade Town Hall to Lv. ") + req; return false; }
        if (res.gold < expansionCost) { lastEventMessage = Lang.t("Нужно ", "Need ") + expansionCost + Lang.t(" золота!", " gold!"); return false; }
        res.gold -= expansionCost; unlockedRadius += 2; expansionCost = (int)(expansionCost * 1.45); int c = SIZE / 2;
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) if (Math.abs(x - c) <= unlockedRadius && Math.abs(y - c) <= unlockedRadius) tiles[x][y].unlocked = true;
        achievements.unlock("EXPAND", this);
        floatingTexts.add(new FloatingText(Lang.t("Территория расширена!", "Territory expanded!"), c, c, new Color(100, 255, 140)));
        return true;
    }

    public boolean clearObstacle(Tile tile) {
        if (!tile.unlocked) return false;
        if (tile.terrain == Tile.Terrain.FOREST && res.gold >= 10) { res.gold -= 10; res.wood += 35; tile.terrain = Tile.Terrain.GRASS; return true; }
        else if (tile.terrain == Tile.Terrain.ROCK && res.gold >= 15) { res.gold -= 15; res.stone += 30; tile.terrain = Tile.Terrain.GRASS; return true; }
        return false;
    }

    public void tick(double dt) {
        double g = 2.0, w = 0, s = 0, f = 0, o = 0, sci = 0, storage = 1200, mult = 1.0, sciMult = 1.0;
        int popCap = 20, happy = 75, army = 5, firePower = 0, rescuePower = 0, activeFires = 0;
        List<Building> all = new ArrayList<>();

        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            Building b = tiles[x][y].building; if (b == null) continue;
            if (!b.isBuilt()) { b.buildProgress += Math.max(dt, 0.05);
                b.buildProgress += dt;
                if (b.isBuilt()) {
                    achievements.unlock("FIRST_BUILD", this);
                    if (b.type == BuildingType.OIL_RIG) achievements.unlock("OIL_BARON", this);
                    if (b.type == BuildingType.FOUNDER_STATUE || b.type == BuildingType.GRAND_LIBRARY) achievements.unlock("WONDER", this);
                }
                continue; // Недостроенное здание не работает
            }
            all.add(b);
            if (b.onFire) { activeFires++; continue; }
            int lv = b.level;
            switch (b.type) {
                case TOWN_HALL -> { g += (4.5 + (lv - 1)); popCap += 15 * lv; }
                case HUT -> { popCap += 12 * lv; }
                case TAVERN -> { happy += 6 * lv; }
                case CLINIC -> { happy += 5 * lv; popCap += 6 * lv; }
                case HOSPITAL -> { happy += 10 * lv; popCap += 14 * lv; }
                case FIRE_STATION -> { firePower += 12 * lv; happy += 3 * lv; }
                case POLICE_STATION -> { happy += 8 * lv; }
                case RESCUE_SERVICE -> { rescuePower += 15 * lv; happy += 5 * lv; }
                case SAWMILL -> { w += (4.5 + (lv - 1)); }
                case MINE -> s += (4.0 + (lv - 1));
                case OIL_PUMP -> { o += (2.8 + (lv - 1)); }
                case OIL_RIG -> { o += (6.5 + (lv - 1)); }
                case FARM -> f += (5.0 + (lv - 1));
                case WINDMILL -> f += (7.5 + (lv - 1));
                case GOLD_MINE -> g += (9.0 + (lv - 1));
                case FACTORY -> { g += (15.0 + (lv - 1)); o -= 1.0 * lv; }
                case POWER_PLANT -> { mult += 0.12 * lv; o -= 1.2 * lv; }
                case WAREHOUSE -> storage += 600 * lv;
                case MARKET -> { f += (3.5 + (lv - 1)); happy += 4 * lv; }
                case BARRACKS -> army += 15 * lv;
                case ARCHERY -> army += 12 * lv;
                case BLACKSMITH -> army += 18 * lv;
                case WATCHTOWER -> army += 10 * lv;
                case ACADEMY -> sci += (3.5 + (lv - 1));
                case PARK -> happy += 7 * lv;
                case FOUNDER_STATUE -> mult += 0.25;
                case GRAND_LIBRARY -> sciMult += 0.50;
            }
        }

        // Календарь и ежемесячный рандомайзер пожаров
        dayTimer += dt;
        if (dayTimer >= 1.5) {
            dayTimer -= 1.5; day++;
            if (day > 30) {
                day = 1; month++; if (month > 12) { month = 1; year++; }
                if (all.size() > 1 && Math.random() < 0.65) {
                    Building t = all.get(new Random().nextInt(all.size()));
                    if (t.type != BuildingType.TOWN_HALL && t.type != BuildingType.FIRE_STATION && !t.onFire) {
                        t.onFire = true; t.fireProgress = 15.0;
                        lastEventMessage = String.format("[01.%02d.%04d] %s «%s»!", month, year, Lang.t("ПОЖАР в здании", "FIRE in"), t.type.getTitle());
                    }
                }
            }
        }

        // Тушение пожаров
        for (int x = 0; x < SIZE; x++) for (int y = 0; y < SIZE; y++) {
            Building b = tiles[x][y].building;
            if (b != null && b.onFire) {
                if (firePower + rescuePower > 0) {
                    b.fireProgress -= (firePower * 0.9 + rescuePower * 1.1) * dt;
                    if (b.fireProgress <= 0) { b.onFire = false; b.fireProgress = 0; achievements.unlock("FIRE_SAFE", this); }
                } else {
                    b.fireProgress += 3.5 * dt;
                    if (b.fireProgress >= 100) { tiles[x][y].building = null; }
                }
            }
        }

        f -= res.population * 0.18;
        if (res.food <= 0) happy -= 25;
        happy -= activeFires * 8;
        happy = Math.max(10, Math.min(100, happy));
        double hm = 0.5 + (happy / 100.0) * 0.7;

        res.goldRate = g * mult * hm;
        res.woodRate = Math.max(w * mult * hm, w);
        res.stoneRate = Math.max(s * mult * hm, s);
        res.foodRate = f * mult;
        res.oilRate = o * mult;
        res.scienceRate = sci * sciMult * hm;
        res.maxPopulation = popCap; res.happiness = happy; res.armyPower = army; res.storageLimit = storage;

        // Выплата золота строго раз в 2 секунды
        pendingGold += res.goldRate * dt;
        goldPayoutTimer += dt;
        if (goldPayoutTimer >= 2.0) {
            res.gold += pendingGold;
            pendingGold = 0;
            goldPayoutTimer -= 2.0;
        }

        res.wood += res.woodRate * dt; res.stone += res.stoneRate * dt;
        res.food += res.foodRate * dt; res.oil += res.oilRate * dt; res.science += res.scienceRate * dt;

        // Рост населения и эмиграция ("Улетели: X")
        if (res.food > 10 && happy >= 50 && res.population < res.maxPopulation && Math.random() < 0.03) {
            res.population++;
        } else if ((res.food <= 0 || happy < 40 || activeFires > 0) && res.population > 1 && Math.random() < 0.04) {
            res.population--;
            departedCitizens++;
        }

        if (res.population >= 100) achievements.unlock("POP_100", this);
        if (res.population >= 500) achievements.unlock("POP_500", this);
        if (res.gold >= 5000) achievements.unlock("GOLD_5K", this);

        gemTimer += dt; if (gemTimer >= 180.0) { gemTimer -= 180.0; res.gems++; lastEventMessage = Lang.t("+1 Изумруд за 3 мин!", "+1 Gem (3 min)!"); }
        res.clampResources();
        floatingTexts.removeIf(ft -> !ft.update());
    }
}
