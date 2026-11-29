package com.citybuilder.android;
import android.app.AlertDialog; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.EditText;
import java.io.*; import java.net.*; import java.util.*;
public class GameView extends View {
    static class Bld { int x, y, type; Bld(int x, int y, int t) { this.x = x; this.y = y; type = t; } }
    private float cx = 0, cy = 0, lx, ly;
    private double gold = 450, wood = 250, stone = 180, food = 220, gemT = 0;
    private int pop = 10, gems = 0, sel = 0, skin = 0, modal = 0;
    private volatile String netStatus = "Offline", serverIp = "192.168.1.5:25565";
    private final String myId = "Mob" + (100 + new Random().nextInt(900));
    private volatile PrintWriter netOut;
    private final List<Bld> blds = new ArrayList<>();
    private final List<Boolean> ach = new ArrayList<>(Arrays.asList(false, false, false, false));
    private final List<Boolean> skUnlocked = new ArrayList<>(Arrays.asList(true, false, false, false, false));
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final SharedPreferences sp;
    public GameView(Context c) { super(c); sp = c.getSharedPreferences("cb25d", Context.MODE_PRIVATE); blds.add(new Bld(0, 0, 99)); loadGame(); }
    public void saveGame() {
        StringBuilder sb = new StringBuilder();
        for (Bld b : blds) if (b.type != 99) sb.append(b.x).append(",").append(b.y).append(",").append(b.type).append(";");
        sp.edit().putFloat("g",(float)gold).putFloat("w",(float)wood).putFloat("s",(float)stone).putFloat("f",(float)food).putInt("pop",pop).putInt("gems",gems).putInt("skin",skin).putString("ip",serverIp).putString("blds",sb.toString()).apply();
    }
    private void loadGame() {
        if (!sp.contains("g")) return;
        gold=sp.getFloat("g",450); wood=sp.getFloat("w",250); stone=sp.getFloat("s",180); food=sp.getFloat("f",220);
        pop=sp.getInt("pop",10); gems=sp.getInt("gems",0); skin=sp.getInt("skin",0); serverIp=sp.getString("ip","192.168.1.5:25565");
        String s = sp.getString("blds","");
        for (String it : s.split(";")) if (it.contains(",")) { List<String> a = Arrays.asList(it.split(",")); blds.add(new Bld(Integer.parseInt(a.get(0)), Integer.parseInt(a.get(1)), Integer.parseInt(a.get(2)))); }
    }
    private void connectServer(String addr) {
        serverIp = addr.trim(); saveGame(); netStatus = "Подключение к " + serverIp + "...";
        new Thread(() -> {
            try {
                List<String> hp = Arrays.asList(serverIp.split(":"));
                String ip = hp.get(0); int port = hp.size() > 1 ? Integer.parseInt(hp.get(1)) : 25565;
                Socket s = new Socket(); s.connect(new InetSocketAddress(ip, port), 4000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                netOut = new PrintWriter(s.getOutputStream(), true); netStatus = "Онлайн: " + serverIp;
                String line;
                while ((line = in.readLine()) != null) {
                    List<String> parts = Arrays.asList(line.split(";"));
                    if (parts.get(0).equals("ONLINE") && parts.size() > 1) netStatus = "Онлайн (" + ip + ") | Игроков: " + parts.get(1);
                    else if (parts.get(0).equals("GIFT") && parts.size() >= 4 && !parts.get(1).equals(myId)) {
                        int amt = Integer.parseInt(parts.get(3));
                        if (parts.get(2).equals("GOLD")) gold += amt; else if (parts.get(2).equals("WOOD")) wood += amt;
                        netStatus = "Подарок: +" + amt + " " + parts.get(2);
                    }
                }
            } catch (Exception e) { netStatus = "Ошибка: " + e.getMessage(); netOut = null; }
        }).start();
    }
    private void askIpDialog() {
        EditText input = new EditText(getContext()); input.setText(serverIp);
        new AlertDialog.Builder(getContext()).setTitle("IP:Порт сервера").setView(input).setPositiveButton("Войти", (d, w) -> connectServer(input.getText().toString())).setNegativeButton("Отмена", null).show();
    }
    private void drawCube(Canvas c, float sx, float sy, float h, int col) {
        int r=Color.red(col), g=Color.green(col), b=Color.blue(col);
        p.setColor(Color.rgb((int)(r*0.75),(int)(g*0.75),(int)(b*0.75))); path.reset(); path.moveTo(sx-40,sy+20); path.lineTo(sx,sy+40); path.lineTo(sx,sy+40-h); path.lineTo(sx-40,sy+20-h); path.close(); c.drawPath(path,p);
        p.setColor(Color.rgb((int)(r*0.55),(int)(g*0.55),(int)(b*0.55))); path.reset(); path.moveTo(sx,sy+40); path.lineTo(sx+40,sy+20); path.lineTo(sx+40,sy+20-h); path.lineTo(sx,sy+40-h); path.close(); c.drawPath(path,p);
        p.setColor(col); path.reset(); path.moveTo(sx,sy-h); path.lineTo(sx+40,sy+20-h); path.lineTo(sx,sy+40-h); path.lineTo(sx-40,sy+20-h); path.close(); c.drawPath(path,p);
    }
    @Override protected void onDraw(Canvas c) {
        int mills=0, mines=0, farms=0, huts=0;
        for(Bld b:blds){ if(b.type==0)huts++; if(b.type==1)mills++; if(b.type==2)mines++; if(b.type==3)farms++; }
        gold += (2.5 + huts*1.5)*0.05; wood += (mills*4.0)*0.05; stone += (mines*4.0)*0.05; food += (farms*4.0 - pop*0.15)*0.05;
        gemT += 0.05; if(gemT>=45){ gemT=0; gems++; }
        if(!ach.get(0) && blds.size()>=2){ ach.set(0,true); gems+=2; } if(!ach.get(1) && pop>=30){ ach.set(1,true); gems+=3; }
        if(!ach.get(2) && gold>=2000){ ach.set(2,true); gems+=4; } if(!ach.get(3) && blds.size()>=10){ ach.set(3,true); gems+=5; }
        List<Integer> grassCols = Arrays.asList(Color.rgb(76,153,76), Color.rgb(215,232,245), Color.rgb(55,145,95), Color.rgb(125,185,115), Color.rgb(28,32,48));
        List<Integer> bldCols = Arrays.asList(Color.rgb(210,105,75), Color.rgb(185,55,65), Color.rgb(245,195,55), Color.rgb(50,165,125), Color.rgb(240,45,165));
        c.drawColor(Color.rgb(18, 24, 34)); float w=getWidth(), h=getHeight();
        p.setColor(grassCols.get(skin));
        for(int x=-6;x<=6;x++) for(int y=-6;y<=6;y++){ float sx=w/2f+cx+(x-y)*40, sy=h/2f+cy+(x+y)*20; path.reset(); path.moveTo(sx,sy); path.lineTo(sx+40,sy+20); path.lineTo(sx,sy+40); path.lineTo(sx-40,sy+20); path.close(); c.drawPath(path,p); }
        Collections.sort(blds, (a,b)->Integer.compare(a.x+a.y, b.x+b.y));
        for(Bld b:blds){ float sx=w/2f+cx+(b.x-b.y)*40, sy=h/2f+cy+(b.x+b.y)*20; int col = b.type==99 ? Color.rgb(235,185,55) : (skin==0 ? (b.type==0?Color.rgb(210,110,75):b.type==1?Color.rgb(160,110,60):b.type==2?Color.rgb(130,140,155):Color.rgb(95,175,70)) : bldCols.get(skin)); drawCube(c, sx, sy, b.type==99?45:28, col); }
        p.setColor(Color.argb(225,15,20,30)); c.drawRect(0,0,w,80,p); p.setColor(Color.WHITE); p.setTextSize(30);
        c.drawText(String.format("Зол:%.0f | Дер:%.0f | Кам:%.0f | Еда:%.0f | Жит:%d | Изумр:%d (%dс)",gold,wood,stone,food,pop,gems,45-(int)gemT),20,50,p);
        p.setColor(Color.rgb(18,65,165)); c.drawRoundRect(15,95,235,165,16,16,p); p.setColor(Color.BLACK); c.drawRect(28,112,64,150,p); p.setColor(Color.WHITE); c.drawRect(31,115,61,147,p); p.setColor(Color.rgb(65,165,75)); c.drawRect(25,124,67,136,p); p.setColor(Color.WHITE); p.setTextSize(28); c.drawText("Магазин",75,140,p);
        p.setColor(Color.rgb(45,130,175)); c.drawRoundRect(15,175,235,240,16,16,p); p.setColor(Color.WHITE); c.drawText("Достижения",32,217,p);
        p.setColor(Color.rgb(45,145,95)); c.drawRoundRect(15,250,235,315,16,16,p); p.setColor(Color.WHITE); c.drawText("Биржа (+Зол)",32,292,p);
        p.setColor(Color.rgb(125,75,185)); c.drawRoundRect(15,325,235,390,16,16,p); p.setColor(Color.WHITE); c.drawText("Серверы",48,367,p);
        if(modal==1){ p.setColor(Color.argb(242,25,30,42)); c.drawRoundRect(w*0.2f,95,w*0.8f,h-135,20,20,p); p.setColor(Color.WHITE); c.drawText("МАГАЗИН СКИНОВ (Изумруды: "+gems+")",w*0.23f,140,p);
            List<String> sn=Arrays.asList("Классика (0)","Зима (2 изумр.)","Империум (4 изумр.)","Сакура (6 изумр.)","Неон (10 изумр.)","Обмен: 10 000 з. -> +1 Изумруд");
            for(int i=0;i<6;i++){ p.setColor(i==5?Color.rgb(40,150,90):Color.rgb(65,75,95)); c.drawRect(w*0.23f,160+i*58,w*0.77f,208+i*58,p); p.setColor(Color.WHITE); c.drawText(sn.get(i),w*0.25f,193+i*58,p); }
        } else if(modal==2){ p.setColor(Color.argb(242,25,30,42)); c.drawRoundRect(w*0.2f,95,w*0.8f,h-135,20,20,p); p.setColor(Color.WHITE); c.drawText("ДОСТИЖЕНИЯ",w*0.23f,140,p);
            List<String> an=Arrays.asList("Первая постройка (+2 изумр.)","30 жителей (+3 изумр.)","2000 золота (+4 изумр.)","10 зданий (+5 изумр.)");
            for(int i=0;i<4;i++){ p.setColor(ach.get(i)?Color.rgb(46,139,87):Color.rgb(70,70,80)); c.drawRect(w*0.23f,170+i*68,w*0.77f,224+i*68,p); p.setColor(Color.WHITE); c.drawText((ach.get(i)?"[OK] ":"[ ] ")+an.get(i),w*0.25f,206+i*68,p); }
        } else if(modal==3){ p.setColor(Color.argb(242,25,30,42)); c.drawRoundRect(w*0.2f,95,w*0.8f,h-135,20,20,p); p.setColor(Color.WHITE); c.drawText("СЕРВЕРЫ — "+netStatus,w*0.23f,140,p);
            List<String> sb=Arrays.asList("Войти в сохранённый ("+serverIp+")","Ввести IP:Порт сервера...","Отправить на сервер +200 Золота","Закрыть");
            for(int i=0;i<4;i++){ p.setColor(i==3?Color.rgb(150,55,55):Color.rgb(85,65,145)); c.drawRect(w*0.23f,170+i*68,w*0.77f,224+i*68,p); p.setColor(Color.WHITE); c.drawText(sb.get(i),w*0.25f,206+i*68,p); }
        }
        List<String> btns=Arrays.asList("Дом (40з)","Лесопилка (50з)","Шахта (80з)","Ферма (45з)");
        for(int i=0;i<4;i++){ p.setColor(sel==i?Color.rgb(46,139,87):Color.rgb(50,60,75)); float bx=15+i*(w/4f); c.drawRect(bx,h-115,bx+w/4f-25,h-15,p); p.setColor(Color.WHITE); c.drawText(btns.get(i),bx+12,h-55,p); }
        postInvalidateDelayed(50);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
        if(e.getAction()==MotionEvent.ACTION_DOWN){ lx=x; ly=y;
            if(modal==1){ List<Integer> pr=Arrays.asList(0,2,4,6,10); for(int i=0;i<5;i++) if(y>160+i*58 && y<208+i*58 && x>w*0.23f && x<w*0.77f){ if(skUnlocked.get(i)||gems>=pr.get(i)){if(!skUnlocked.get(i))gems-=pr.get(i); skUnlocked.set(i,true); skin=i; saveGame();} return true; } if(y>160+5*58 && y<208+5*58 && gold>=10000){ gold-=10000; gems++; saveGame(); return true; } modal=0; return true; }
            if(modal==2){ modal=0; return true; }
            if(modal==3){ for(int i=0;i<4;i++) if(y>170+i*68 && y<224+i*68 && x>w*0.23f && x<w*0.77f){ if(i==0)connectServer(serverIp); else if(i==1)askIpDialog(); else if(i==2 && netOut!=null && gold>=200){gold-=200; netOut.println("GIFT;"+myId+";GOLD;200"); netStatus="Отправлено +200 золота!";} else if(i==3)modal=0; return true; } modal=0; return true; }
            if(x>=15 && x<=235 && y>=95 && y<=165){ modal=1; return true; } if(x>=15 && x<=235 && y>=175 && y<=240){ modal=2; return true; }
            if(x>=15 && x<=235 && y>=250 && y<=315){ if(wood>=100){wood-=100;gold+=120;} else if(stone>=100){stone-=100;gold+=150;} saveGame(); return true; }
            if(x>=15 && x<=235 && y>=325 && y<=390){ modal=3; return true; }
            if(y>h-115){ sel=Math.min(3,(int)(x/(w/4f))); return true; }
            float dx=(x-w/2f-cx)/40f, dy=(y-h/2f-cy)/20f; int gx=Math.round((dx+dy)/2f), gy=Math.round((dy-dx)/2f);
            if(Math.abs(gx)<=6 && Math.abs(gy)<=6){ for(Bld b:blds) if(b.x==gx && b.y==gy) return true; List<Integer> cost=Arrays.asList(40,50,80,45); if(gold>=cost.get(sel)){ gold-=cost.get(sel); blds.add(new Bld(gx,gy,sel)); if(sel==0)pop+=5; saveGame(); } }
        } else if(e.getAction()==MotionEvent.ACTION_MOVE && modal==0){ cx+=x-lx; cy+=y-ly; lx=x; ly=y; }
        return true;
    }
}