package com.citybuilder;
public class ResourceManager {
    public double gold=450, wood=250, stone=180, food=220, oil=0, science=0, storageLimit=1200;
    public double goldRate=0, woodRate=0, stoneRate=0, foodRate=0, oilRate=0, scienceRate=0;
    public int population=10, maxPopulation=20, happiness=75, armyPower=5, gems=0;
    public boolean canAfford(int g,int w,int s,int o){return gold>=g && wood>=w && stone>=s && oil>=o;}
    public void spend(int g,int w,int s,int o){gold-=g;wood-=w;stone-=s;oil-=o;}
    public void clampResources(){
        gold=Math.max(0,gold); wood=Math.max(0,Math.min(storageLimit,wood));
        stone=Math.max(0,Math.min(storageLimit,stone)); food=Math.max(0,Math.min(storageLimit,food));
        oil=Math.max(0,Math.min(storageLimit,oil));
    }
}