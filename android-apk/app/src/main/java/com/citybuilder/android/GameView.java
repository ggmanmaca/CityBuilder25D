package com.citybuilder.android;
import android.content.Context; import android.graphics.*; import android.view.*;
public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private Thread t; private volatile boolean run;
    private float cx=0, cy=0, lx, ly, zoom=1.0f;
    private double gold=450, wood=250, stone=180, food=220;
    private int pop=10, huts=0, farms=0, mills=0, mines=0, sel=0;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    public GameView(Context c) { super(c); getHolder().addCallback(this); }
    @Override public void surfaceCreated(SurfaceHolder h) { run=true; t=new Thread(this); t.start(); }
    @Override public void surfaceDestroyed(SurfaceHolder h) { run=false; }
    @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int hg) {}
    @Override public void run() {
        while(run) {
            gold += (2.0 + huts*1.5)*0.05; wood += (mills*4.0)*0.05; stone += (mines*4.0)*0.05; food += (farms*4.0 - pop*0.18)*0.05;
            Canvas c = getHolder().lockCanvas();
            if(c!=null){ try { drawGame(c); } finally { getHolder().unlockCanvasAndPost(c); } }
            try { Thread.sleep(50); } catch(Exception ignored){}
        }
    }
    private void drawGame(Canvas c) {
        c.drawColor(Color.rgb(22, 28, 38));
        float w=getWidth(), h=getHeight();
        p.setColor(Color.rgb(76, 153, 76));
        for(int x=-6;x<=6;x++) for(int y=-6;y<=6;y++){
            float sx = w/2f + cx + (x-y)*42*zoom, sy = h/2f + cy + (x+y)*21*zoom;
            Path path = new Path(); path.moveTo(sx,sy); path.lineTo(sx+42*zoom,sy+21*zoom); path.lineTo(sx,sy+42*zoom); path.lineTo(sx-42*zoom,sy+21*zoom); path.close();
            c.drawPath(path, p);
        }
        p.setColor(Color.argb(220, 15, 20, 30)); c.drawRect(0, 0, w, 90, p);
        p.setColor(Color.WHITE); p.setTextSize(34);
        c.drawText(String.format("Золото:%.0f | Дерево:%.0f | Камень:%.0f | Еда:%.0f | Жители:%d", gold, wood, stone, food, pop), 25, 55, p);
        String[] btns = {"Дом (40з)", "Лесопилка (50з)", "Шахта (80з)", "Ферма (45з)"};
        for(int i=0;i<4;i++){
            p.setColor(sel==i ? Color.rgb(46,139,87) : Color.rgb(50,60,75));
            float bx = 20 + i*(w/4f); c.drawRect(bx, h-130, bx + w/4f - 30, h-20, p);
            p.setColor(Color.WHITE); p.setTextSize(30); c.drawText(btns[i], bx+15, h-65, p);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            lx=x; ly=y;
            if(y > h-130){ sel = Math.min(3, (int)(x / (w/4f))); return true; }
            if(sel==0 && gold>=40){ gold-=40; huts++; pop+=5; }
            else if(sel==1 && gold>=50){ gold-=50; mills++; }
            else if(sel==2 && gold>=80){ gold-=80; mines++; }
            else if(sel==3 && gold>=45){ gold-=45; farms++; }
        } else if(e.getAction()==MotionEvent.ACTION_MOVE){ cx += x-lx; cy += y-ly; lx=x; ly=y; }
        return true;
    }
}