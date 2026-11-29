package com.citybuilder.android;
import android.content.*; import android.graphics.*; import android.view.*; import java.util.*;
public class GameView extends View {
    static class Bld { int x, y, type; Bld(int x,int y,int t){this.x=x;this.y=y;type=t;} }
    private float cx=0, cy=0, lx, ly;
    private double gold=450, wood=250, stone=180, food=220, gemT=0;
    private int pop=10, gems=0, sel=0, skin=0, modal=0;
    private final List<Bld> blds = new ArrayList<>();
    private final boolean[] ach = new boolean[4];
    private final boolean[] skUnlocked = new boolean[]{true, false, false, false, false};
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final SharedPreferences sp;
    public GameView(Context c) {
        super(c); sp = c.getSharedPreferences("cb25d", Context.MODE_PRIVATE);
        blds.add(new Bld(0, 0, 99)); loadGame();
    }
    public void saveGame() {
        StringBuilder sb = new StringBuilder();
        for (Bld b : blds) if (b.type != 99) sb.append(b.x).append(",").append(b.y).append(",").append(b.type).append(";");
        sp.edit().putFloat("g",(float)gold).putFloat("w",(float)wood).putFloat("s",(float)stone).putFloat("f",(float)food)
          .putInt("pop",pop).putInt("gems",gems).putInt("skin",skin).putString("blds",sb.toString()).apply();
    }
    private void loadGame() {
        if (!sp.contains("g")) return;
        gold=sp.getFloat("g",450); wood=sp.getFloat("w",250); stone=sp.getFloat("s",180); food=sp.getFloat("f",220);
        pop=sp.getInt("pop",10); gems=sp.getInt("gems",0); skin=sp.getInt("skin",0);
        String s = sp.getString("blds","");
        for (String it : s.split(";")) if (it.contains(",")) { String[] a=it.split(","); blds.add(new Bld(Integer.parseInt(a[0]),Integer.parseInt(a[1]),Integer.parseInt(a[2]))); }
    }
    private void drawCube(Canvas c, float sx, float sy, float h, int col) {
        int r=Color.red(col), g=Color.green(col), b=Color.blue(col);
        p.setColor(Color.rgb((int)(r*0.75),(int)(g*0.75),(int)(b*0.75)));
        path.reset(); path.moveTo(sx-40,sy+20); path.lineTo(sx,sy+40); path.lineTo(sx,sy+40-h); path.lineTo(sx-40,sy+20-h); path.close(); c.drawPath(path,p);
        p.setColor(Color.rgb((int)(r*0.55),(int)(g*0.55),(int)(b*0.55)));
        path.reset(); path.moveTo(sx,sy+40); path.lineTo(sx+40,sy+20); path.lineTo(sx+40,sy+20-h); path.lineTo(sx,sy+40-h); path.close(); c.drawPath(path,p);
        p.setColor(col);
        path.reset(); path.moveTo(sx,sy-h); path.lineTo(sx+40,sy+20-h); path.lineTo(sx,sy+40-h); path.lineTo(sx-40,sy+20-h); path.close(); c.drawPath(path,p);
    }
    @Override protected void onDraw(Canvas c) {
        int mills=0, mines=0, farms=0, huts=0;
        for(Bld b:blds){ if(b.type==0)huts++; if(b.type==1)mills++; if(b.type==2)mines++; if(b.type==3)farms++; }
        gold += (2.5 + huts*1.5)*0.05; wood += (mills*4.0)*0.05; stone += (mines*4.0)*0.05; food += (farms*4.0 - pop*0.15)*0.05;
        gemT += 0.05; if(gemT>=45){ gemT=0; gems++; }
        if(!ach[0] && blds.size()>=2){ ach[0]=true; gems+=2; }
        if(!ach[1] && pop>=30){ ach[1]=true; gems+=3; }
        if(!ach[2] && gold>=2000){ ach[2]=true; gems+=4; }
        if(!ach[3] && blds.size()>=10){ ach[3]=true; gems+=5; }
        int[] grassCols = new int[]{Color.rgb(76,153,76), Color.rgb(215,232,245), Color.rgb(55,145,95), Color.rgb(125,185,115), Color.rgb(28,32,48)};
        int[] bldCols = new int[]{Color.rgb(210,105,75), Color.rgb(185,55,65), Color.rgb(245,195,55), Color.rgb(50,165,125), Color.rgb(240,45,165)};
        c.drawColor(Color.rgb(18, 24, 34)); float w=getWidth(), h=getHeight();
        p.setColor(grassCols[skin]);
        for(int x=-6;x<=6;x++) for(int y=-6;y<=6;y++){
            float sx=w/2f+cx+(x-y)*40, sy=h/2f+cy+(x+y)*20;
            path.reset(); path.moveTo(sx,sy); path.lineTo(sx+40,sy+20); path.lineTo(sx,sy+40); path.lineTo(sx-40,sy+20); path.close(); c.drawPath(path,p);
        }
        Collections.sort(blds, (a,b)->Integer.compare(a.x+a.y, b.x+b.y));
        for(Bld b:blds){
            float sx=w/2f+cx+(b.x-b.y)*40, sy=h/2f+cy+(b.x+b.y)*20;
            int col = b.type==99 ? Color.rgb(235,185,55) : (skin==0 ? (b.type==0?Color.rgb(210,110,75):b.type==1?Color.rgb(160,110,60):b.type==2?Color.rgb(130,140,155):Color.rgb(95,175,70)) : bldCols[skin]);
            drawCube(c, sx, sy, b.type==99?45:28, col);
        }
        p.setColor(Color.argb(225,15,20,30)); c.drawRect(0,0,w,80,p);
        p.setColor(Color.WHITE); p.setTextSize(30);
        c.drawText(String.format("Зол:%.0f | Дер:%.0f | Кам:%.0f | Еда:%.0f | Жит:%d | Изумр:%d (%dс)",gold,wood,stone,food,pop,gems,45-(int)gemT),20,50,p);
        p.setColor(Color.rgb(18,65,165)); c.drawRoundRect(15,100,235,175,16,16,p);
        p.setColor(Color.BLACK); c.drawRect(28,122,64,160,p);
        p.setColor(Color.WHITE); c.drawRect(31,125,61,157,p);
        p.setColor(Color.rgb(65,165,75)); c.drawRect(25,134,67,146,p);
        p.setColor(Color.WHITE); p.setTextSize(28); c.drawText("Магазин",75,147,p);
        p.setColor(Color.rgb(45,130,175)); c.drawRoundRect(15,190,235,260,16,16,p);
        p.setColor(Color.WHITE); c.drawText("Достижения",32,235,p); p.setColor(Color.rgb(45,145,95)); c.drawRoundRect(15,275,235,345,16,16,p); p.setColor(Color.WHITE); c.drawText("Биржа (+Зол)",32,320,p);
        if(modal==1){
            p.setColor(Color.argb(240,25,30,42)); c.drawRoundRect(w*0.2f,100,w*0.8f,h-150,20,20,p);
            p.setColor(Color.WHITE); c.drawText("МАГАЗИН СКИНОВ (Изумруды: "+gems+") — Нажми чтобы закрыть",w*0.23f,150,p);
            String[] sn=new String[]{"Классика (0)","Зима (2 изумр.)","Империум (4 изумр.)","Сакура (6 изумр.)","Неон (10 изумр.)","Обмен: 10 000 з. -> +1 Изумруд"};
            for(int i=0;i<6;i++){ p.setColor(i==5?Color.rgb(40,150,90):Color.rgb(65,75,95)); c.drawRect(w*0.23f,175+i*62,w*0.77f,225+i*62,p); p.setColor(Color.WHITE); c.drawText(sn[i],w*0.25f,210+i*62,p); }
        } else if(modal==2){
            p.setColor(Color.argb(240,25,30,42)); c.drawRoundRect(w*0.2f,100,w*0.8f,h-150,20,20,p);
            p.setColor(Color.WHITE); c.drawText("ДОСТИЖЕНИЯ (Нажми чтобы закрыть)",w*0.23f,150,p);
            String[] an=new String[]{"Первая постройка (+2 изумр.)","30 жителей (+3 изумр.)","2000 золота (+4 изумр.)","10 зданий (+5 изумр.)"};
            for(int i=0;i<4;i++){ p.setColor(ach[i]?Color.rgb(46,139,87):Color.rgb(70,70,80)); c.drawRect(w*0.23f,180+i*70,w*0.77f,235+i*70,p); p.setColor(Color.WHITE); c.drawText((ach[i]?"[OK] ":"[ ] ")+an[i],w*0.25f,217+i*70,p); }
        }
        String[] btns=new String[]{"Дом (40з)","Лесопилка (50з)","Шахта (80з)","Ферма (45з)"};
        for(int i=0;i<4;i++){ p.setColor(sel==i?Color.rgb(46,139,87):Color.rgb(50,60,75)); float bx=15+i*(w/4f); c.drawRect(bx,h-115,bx+w/4f-25,h-15,p); p.setColor(Color.WHITE); c.drawText(btns[i],bx+12,h-55,p); }
        postInvalidateDelayed(50);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            lx=x; ly=y;
            if(modal==1){
                int[] pr=new int[]{0,2,4,6,10};
                for(int i=0;i<5;i++) if(y>175+i*62 && y<225+i*62 && x>w*0.23f && x<w*0.77f){ if(skUnlocked[i]||gems>=pr[i]){if(!skUnlocked[i])gems-=pr[i]; skUnlocked[i]=true; skin=i; saveGame();} return true; }
                if(y>175+5*62 && y<225+5*62 && gold>=10000){ gold-=10000; gems++; saveGame(); return true; }
                modal=0; return true;
            }
            if(modal==2){ modal=0; return true; }
            if(x>=15 && x<=235 && y>=100 && y<=175){ modal=1; return true; }
            if(x>=15 && x<=235 && y>=190 && y<=260){ modal=2; return true; } if(x>=15 && x<=235 && y>=275 && y<=345){ if(wood>=100){wood-=100;gold+=120;} else if(stone>=100){stone-=100;gold+=150;} saveGame(); return true; }
            if(y>h-115){ sel=Math.min(3,(int)(x/(w/4f))); return true; }
            float dx=(x-w/2f-cx)/40f, dy=(y-h/2f-cy)/20f;
            int gx=Math.round((dx+dy)/2f), gy=Math.round((dy-dx)/2f);
            if(Math.abs(gx)<=6 && Math.abs(gy)<=6){
                for(Bld b:blds) if(b.x==gx && b.y==gy) return true;
                int[] cost=new int[]{40,50,80,45};
                if(gold>=cost[sel]){ gold-=cost[sel]; blds.add(new Bld(gx,gy,sel)); if(sel==0)pop+=5; saveGame(); }
            }
        } else if(e.getAction()==MotionEvent.ACTION_MOVE && modal==0){ cx+=x-lx; cy+=y-ly; lx=x; ly=y; }
        return true;
    }
}