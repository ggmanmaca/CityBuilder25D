package com.citybuilder;
public class ResourceManager {
    public double gold = 650, wood = 320, stone = 260, food = 200, oil = 40, science = 0;
    public int gems = 0, population = 15, maxPopulation = 30, happiness = 85, armyPower = 10;
    public double storageLimit = 1200;
    public double goldRate, woodRate, stoneRate, foodRate, oilRate, scienceRate;
    public boolean canAfford(int g, int w, int s, int o) { return gold >= g && wood >= w && stone >= s && oil >= o; }
    public void spend(int g, int w, int s, int o) { gold -= g; wood -= w; stone -= s; oil -= o; }
    public void clampResources() {
        gold = Math.min(storageLimit * 2, Math.max(0, gold));
        wood = Math.min(storageLimit, Math.max(0, wood));
        stone = Math.min(storageLimit, Math.max(0, stone));
        food = Math.min(storageLimit, Math.max(0, food));
        oil = Math.min(storageLimit, Math.max(0, oil));
    }
}
