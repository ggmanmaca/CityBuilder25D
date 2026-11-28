package com.citybuilder.android;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import com.citybuilder.*;

public class GameView extends View {
    public final WorldMap world;
    public BuildingType selectedToBuild = null;
    public Tile selectedTile = null;
    private float camX = 0, camY = 0, zoom = 1.15f, lastX, lastY, animTime = 0;
    private boolean isDragging = false;
    private final ScaleGestureDetector scaleDetector;
    private final Runnable onStateChanged;
    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG), pStroke = new Paint(Paint.ANTI_ALIAS_FLAG), pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final float TW = 96f, TH = 48f;

    public GameView(Context ctx, WorldMap world, Runnable onStateChanged) {
        super(ctx);
        this.world = world; this.onStateChanged = onStateChanged;
        pStroke.setStyle(Paint.Style.STROKE); pStroke.setStrokeWidth(2f);
        pText.setTextSize(22f); pText.setFakeBoldText(true); pText.setTextAlign(Paint.Align.CENTER);
        scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector d) {
                zoom = Math.max(0.45f, Math.min(2.6f, zoom * d.getScaleFactor())); invalidate(); return true;
            }
        });
    }

    public void updateAnim(float dt) { animTime += dt; invalidate(); }

    private PointF g2s(float gx, float gy) {
        float off = WorldMap.SIZE * 0.5f, rx = gx - off, ry = gy - off;
        return new PointF((rx - ry) * (TW * 0.5f) * zoom + getWidth() * 0.5f + camX, (rx + ry) * (TH * 0.5f) * zoom + getHeight() * 0.5f + camY);
    }

    private Tile s2t(float sx, float sy) {
        float cx = (sx - getWidth() * 0.5f - camX) / zoom, cy = (sy - getHeight() * 0.5f - camY) / zoom, off = WorldMap.SIZE * 0.5f;
        int gx = (int) Math.floor((cx / (TW * 0.5f) + cy / (TH * 0.5f)) * 0.5f + off);
        int gy = (int) Math.floor((cy / (TH * 0.5f) - cx / (TW * 0.5f)) * 0.5f + off);
        return (gx >= 0 && gx < WorldMap.SIZE && gy >= 0 && gy < WorldMap.SIZE) ? world.tiles[gx][gy] : null;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        scaleDetector.onTouchEvent(e);
        if (e.getPointerCount() > 1) { isDragging = false; return true; }
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> { lastX = e.getX(); lastY = e.getY(); isDragging = false; }
            case MotionEvent.ACTION_MOVE -> {
                float dx = e.getX() - lastX, dy = e.getY() - lastY;
                if (Math.hypot(dx, dy) > 12) isDragging = true;
                if (isDragging) { camX += dx; camY += dy; lastX = e.getX(); lastY = e.getY(); invalidate(); }
            }
            case MotionEvent.ACTION_UP -> { if (!isDragging) handleTap(e.getX(), e.getY()); }
        }
        return true;
    }

    private void handleTap(float x, float y) {
        Tile t = s2t(x, y); if (t == null) return; selectedTile = t;
        if (selectedToBuild != null) {
            BuildingType bt = selectedToBuild;
            if (bt == BuildingType.TOWN_HALL) world.lastEventMessage = "Мэрия только 1!";
            else if (!t.unlocked) world.lastEventMessage = "За границей города! Нажмите «+Земля».";
            else if (t.building != null) world.lastEventMessage = "Клетка занята!";
            else if (bt.waterOnly && t.terrain != Tile.Terrain.WATER) world.lastEventMessage = "Нефтевышка ставится ТОЛЬКО на воду!";
            else if (!bt.waterOnly && t.terrain == Tile.Terrain.WATER) world.lastEventMessage = "Строится только на земле!";
            else if (!bt.waterOnly && t.terrain != Tile.Terrain.GRASS) world.lastEventMessage = "Сначала расчистите клетку!";
            else if (world.res.canAfford(bt.costGold, bt.costWood, bt.costStone, bt.costOil)) {
                world.res.spend(bt.costGold, bt.costWood, bt.costStone, bt.costOil);
                t.building = new Building(bt, t.gx, t.gy);
                world.lastEventMessage = "Построено: " + bt.getTitle();
            } else world.lastEventMessage = "Не хватает ресурсов!";
        }
        if (onStateChanged != null) onStateChanged.run(); invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        c.drawColor(Color.rgb(20, 27, 36));
        for (int s = 0; s < WorldMap.SIZE * 2 - 1; s++) for (int gx = 0; gx < WorldMap.SIZE; gx++) {
            int gy = s - gx; if (gy >= 0 && gy < WorldMap.SIZE) drawTile(c, world.tiles[gx][gy]);
        }
        for (int s = 0; s < WorldMap.SIZE * 2 - 1; s++) for (int gx = 0; gx < WorldMap.SIZE; gx++) {
            int gy = s - gx; if (gy < 0 || gy >= WorldMap.SIZE) continue;
            Tile t = world.tiles[gx][gy];
            if (t.building != null) drawBuilding(c, t.building);
            else if (t.terrain == Tile.Terrain.FOREST) drawTree(c, t);
            else if (t.terrain == Tile.Terrain.ROCK) drawRock(c, t);
        }
    }

    private Path diamond(float gx, float gy, float sc) {
        float d = (1 - sc) * 0.5f;
        PointF p0 = g2s(gx+d, gy+d), p1 = g2s(gx+1-d, gy+d), p2 = g2s(gx+1-d, gy+1-d), p3 = g2s(gx+d, gy+1-d);
        Path path = new Path(); path.moveTo(p0.x, p0.y); path.lineTo(p1.x, p1.y); path.lineTo(p2.x, p2.y); path.lineTo(p3.x, p3.y); path.close();
        return path;
    }

    private void drawTile(Canvas c, Tile t) {
        Path p = diamond(t.gx, t.gy, 1f);
        int col = switch (t.terrain) { case GRASS -> Color.rgb(74,150,70); case FOREST -> Color.rgb(56,125,54); case ROCK -> Color.rgb(115,120,125); case WATER -> Color.rgb(40,122,195); };
        if (!t.unlocked) col = Color.rgb(Color.red(col)/3, Color.green(col)/3, Color.blue(col)/3);
        pFill.setColor(col); c.drawPath(p, pFill);
        pStroke.setColor(t == selectedTile ? Color.YELLOW : Color.argb(30, 255, 255, 255)); c.drawPath(p, pStroke);
    }

    private void drawTree(Canvas c, Tile t) {
        PointF p = g2s(t.gx+0.5f, t.gy+0.5f); int a = t.unlocked ? 255 : 90;
        pFill.setColor(Color.argb(a, 105, 68, 38)); c.drawRect(p.x-4*zoom, p.y-16*zoom, p.x+4*zoom, p.y, pFill);
        pFill.setColor(Color.argb(a, 40, 135, 48)); c.drawCircle(p.x, p.y-24*zoom, 15*zoom, pFill);
    }

    private void drawRock(Canvas c, Tile t) {
        PointF p = g2s(t.gx+0.5f, t.gy+0.5f); pFill.setColor(Color.argb(t.unlocked ? 255 : 90, 145, 152, 160));
        c.drawCircle(p.x, p.y-8*zoom, 13*zoom, pFill);
    }

    private void drawBuilding(Canvas c, Building b) {
        float h = b.getVisualHeight() * 1.2f; PointF p = g2s(b.gx+0.5f, b.gy+0.5f);
        int r = b.type.baseColor.getRed(), g = b.type.baseColor.getGreen(), bl = b.type.baseColor.getBlue();
        pFill.setColor(Color.rgb(r, g, bl));
        c.drawRect(p.x - 22*zoom, p.y - h*zoom, p.x + 22*zoom, p.y, pFill);
        if (b.onFire) { pFill.setColor(Color.rgb(255, 70, 0)); c.drawCircle(p.x, p.y - h*zoom, 14*zoom, pFill); }
        if (zoom >= 0.65f) {
            pText.setColor(Color.WHITE);
            c.drawText((b.onFire ? "[ПОЖАР!] " : "") + b.type.getTitle() + " [" + b.level + "]", p.x, p.y - (h + 10)*zoom, pText);
        }
    }
}
