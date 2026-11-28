package com.citybuilder;
import java.awt.Color; import java.util.*;
public class SkinManager {
    public static class Skin {
        public final String id, nr, ne; public final int price; public final Color g, w, t, r; public boolean ok;
        public Skin(String id,String nr,String ne,int p,Color g,Color w,Color t,Color r,boolean ok){this.id=id;this.nr=nr;this.ne=ne;price=p;this.g=g;this.w=w;this.t=t;this.r=r;this.ok=ok;}
        public String name(){return Lang.isEn?ne:nr;}
    }
    public final List<Skin> skins=new ArrayList<>(); public Skin active;
    public SkinManager(){
        skins.add(new Skin("CLASSIC","Классика","Classic",0,new Color(76,153,76),new Color(52,132,205),new Color(34,110,34),new Color(195,85,65),true));
        skins.add(new Skin("WINTER","Зимняя сказка","Winter Frost",2,new Color(220,235,245),new Color(110,185,235),new Color(175,215,230),new Color(185,55,65),false));
        skins.add(new Skin("EMPIRE","Золотой Империум","Golden Empire",4,new Color(55,145,95),new Color(40,150,185),new Color(45,120,65),new Color(245,195,55),false));
        skins.add(new Skin("SAKURA","Сакура и Нефрит","Sakura & Jade",6,new Color(125,185,115),new Color(65,195,185),new Color(245,155,195),new Color(50,165,125),false));
        skins.add(new Skin("NEON","Киберпанк Неон","Cyber Neon",10,new Color(28,32,48),new Color(0,210,235),new Color(165,45,215),new Color(240,45,165),false));
        active=skins.get(0);
    }
}