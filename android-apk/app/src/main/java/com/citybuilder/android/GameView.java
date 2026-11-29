package com.citybuilder.android;
import android.content.Context; import android.graphics.*; import android.view.*;
public class GameView extends View {
    private float cx=0, cy=0, lx, ly;
    private double gold=450, wood=250, stone=180, food=220;
    private int pop=10, huts=0, farms=0, mills=0, mines=0, sel=0;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tile = new Path();
    public GameView(Context c) { super(c); }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        gold += (2.0 + huts*1.5)*0.05; wood += (mills*4.0)*0.05; stone += (mines*4.0)*0.05; food += (farms*4.0 - pop*0.18)*0.05;
        c.drawColor(Color.rgb(22, 28, 38));
        float w=getWidth(), h=getHeight();
        p.setColor(Color.rgb(76, 153, 76));
        for(int x=-5;x<=5;x++) for(int y=-5;y<=5;y++){
            float sx = w/2f + cx + (x-y)*44, sy = h/2f + cy + (x+y)*22;
            tile.reset(); tile.moveTo(sx,sy); tile.lineTo(sx+44,sy+22); tile.lineTo(sx,sy+44); tile.lineTo(sx-44,sy+22); tile.close();
            c.drawPath(tile, p);
        }
        p.setColor(Color.argb(225, 15, 20, 30)); c.drawRect(0, 0, w, 85, p);
        p.setColor(Color.WHITE); p.setTextSize(32);
        c.drawText(String.format("Золото:%.0f | Дерево:%.0f | Камень:%.0f | Еда:%.0f | Жители:%d", gold, wood, stone, food, pop), 20, 52, p);
        String[] btns = {"Дом (40з)", "Лесопилка (50з)", "Шахта (80з)", "Ферма (45з)"};
        for(int i=0;i<4;i++){
            p.setColor(sel==i ? Color.rgb(46,139,87) : Color.rgb(50,60,75));
            float bx = 15 + i*(w/4f); c.drawRect(bx, h-120, bx + w/4f - 25, h-15, p);
            p.setColor(Color.WHITE); p.setTextSize(28); c.drawText(btns[i], bx+12, h-58, p);
        }
        postInvalidateDelayed(50);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            lx=x; ly=y;
            if(y > h-120){ sel = Math.min(3, (int)(x / (w/4f))); return true; }
            if(sel==0 && gold>=40){ gold-=40; huts++; pop+=5; }
            else if(sel==1 && gold>=50){ gold-=50; mills++; }
            else if(sel==2 && gold>=80){ gold-=80; mines++; }
            else if(sel==3 && gold>=45){ gold-=45; farms++; }
        } else if(e.getAction()==MotionEvent.ACTION_MOVE){ cx += x-lx; cy += y-ly; lx=x; ly=y; }
        return true;
    }
p.setColor(Color.rgb(18,65,165)); c.drawRoundRect(15,100,235,175,16,16,p);
        p.setColor(Color.BLACK); c.drawRect(28,122,64,160,p);
        p.setColor(Color.WHITE); c.drawRect(31,125,61,157,p);
        p.setColor(Color.rgb(65,165,75)); c.drawRect(25,134,67,146,p);
        }