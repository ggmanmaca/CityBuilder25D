package com.citybuilder;
import java.io.*; import java.nio.file.*; import java.util.*;
import static java.lang.reflect.Array.get;
public class SaveManager {
    private static final Path F = Paths.get(System.getProperty("user.home"), ".citybuilder25d.save");
    private static String s(Object a, int i) { return (String)get(a, i); }
    public static void save(WorldMap w) {
        try (PrintWriter o = new PrintWriter(Files.newBufferedWriter(F))) {
            o.printf(Locale.US,"R;%.1f;%.1f;%.1f;%.1f;%.1f;%d;%d;%d;%d;%d;%d;%s%n",w.res.gold,w.res.wood,w.res.stone,w.res.food,w.res.oil,w.res.population,w.departedCitizens,w.res.gems,w.unlockedRadius,w.expansionCost,w.day,w.month,w.skinManager.active.id);
            for(var sk:w.skinManager.skins) if(sk.ok) o.println("S;"+sk.id);
            for(var ac:w.achievements.list) if(ac.unlocked) o.println("A;"+ac.id);
            for(int x=0;x<WorldMap.SIZE;x++) for(int y=0;y<WorldMap.SIZE;y++){ Tile t=w.tiles[x][y]; o.println("T;"+x+";"+y+";"+t.terrain+";"+t.unlocked+";"+(t.building==null?"N":t.building.type+":"+t.building.level)); }
            w.lastEventMessage=Lang.t("Сохранено!","Saved!");
        } catch(Exception e){ w.lastEventMessage="Err:"+e; }
    }
    public static void load(WorldMap w) {
        if(!Files.exists(F)){ w.lastEventMessage=Lang.t("Нет сохранения!","No save!"); return; }
        try { for(String l:Files.readAllLines(F)){ String[] p=l.split(";"); String k=s(p,0);
            if(k.equals("R")){ w.res.gold=Double.parseDouble(s(p,1));w.res.wood=Double.parseDouble(s(p,2));w.res.stone=Double.parseDouble(s(p,3));w.res.food=Double.parseDouble(s(p,4));w.res.oil=Double.parseDouble(s(p,5));w.res.population=Integer.parseInt(s(p,6));w.departedCitizens=Integer.parseInt(s(p,7));w.res.gems=Integer.parseInt(s(p,8));w.unlockedRadius=Integer.parseInt(s(p,9));w.expansionCost=Integer.parseInt(s(p,10));w.day=Integer.parseInt(s(p,11));w.month=Integer.parseInt(s(p,12)); for(var sk:w.skinManager.skins) if(sk.id.equals(s(p,13))){sk.ok=true;w.skinManager.active=sk;} }
            else if(k.equals("S")){ for(var sk:w.skinManager.skins) if(sk.id.equals(s(p,1))) sk.ok=true; }
            else if(k.equals("A")){ for(var ac:w.achievements.list) if(ac.id.equals(s(p,1))) ac.unlocked=true; }
            else if(k.equals("T")){ int x=Integer.parseInt(s(p,1)),y=Integer.parseInt(s(p,2)); w.tiles[x][y].terrain=Tile.Terrain.valueOf(s(p,3)); w.tiles[x][y].unlocked=Boolean.parseBoolean(s(p,4)); if(s(p,5).equals("N")) w.tiles[x][y].building=null; else { String[] b=s(p,5).split(":"); Building nb=new Building(BuildingType.valueOf(s(b,0)),x,y,true); nb.level=Integer.parseInt(s(b,1)); w.tiles[x][y].building=nb; } }
        } w.lastEventMessage=Lang.t("Загружено!","Loaded!"); } catch(Exception e){ w.lastEventMessage="Err:"+e; }
    }
}