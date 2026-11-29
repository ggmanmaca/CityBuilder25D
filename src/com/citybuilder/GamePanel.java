package com.citybuilder;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;

public class GamePanel extends JPanel {
    public final WorldMap world;
    public BuildingType selectedToBuild = null;
    public Tile selectedTile = null, hoveredTile = null;
    private double camX = 0, camY = 0, zoom = 0.95, animTime = 0;
    private Point lastDrag;
    private final Runnable onSelectionChanged;
    private static final int TW = 76, TH = 38;
    private static final Font F_LBL = new Font("SansSerif", Font.BOLD, 11), F_FLT = new Font("SansSerif", Font.BOLD, 13);

    public GamePanel(WorldMap world, Runnable onSelectionChanged) {
        this.world = world; this.onSelectionChanged = onSelectionChanged;
        setDoubleBuffered(true); setBackground(new Color(20, 27, 36));
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) lastDrag = e.getPoint();
                else if (SwingUtilities.isLeftMouseButton(e)) handleClick(e.getPoint());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (lastDrag != null) { camX += e.getX() - lastDrag.x; camY += e.getY() - lastDrag.y; lastDrag = e.getPoint(); repaint(); }
            }
            public void mouseMoved(MouseEvent e) { Tile p = hoveredTile; hoveredTile = screenToTile(e.getPoint()); if (p != hoveredTile) repaint(); }
        });
        addMouseWheelListener(e -> { zoom = Math.max(0.35, Math.min(2.2, zoom * (e.getWheelRotation() < 0 ? 1.1 : 0.9))); repaint(); });
    }

    public void updateAnimation(double dt) { animTime += dt; }

    private Point2D.Double g2s(double gx, double gy) {
        double off = WorldMap.SIZE * 0.5, rx = gx - off, ry = gy - off;
        return new Point2D.Double((rx - ry) * (TW * 0.5) * zoom + getWidth() * 0.5 + camX, (rx + ry) * (TH * 0.5) * zoom + getHeight() * 0.5 + camY);
    }

    private Tile screenToTile(Point p) {
        double cx = (p.x - getWidth() * 0.5 - camX) / zoom, cy = (p.y - getHeight() * 0.5 - camY) / zoom, off = WorldMap.SIZE * 0.5;
        int gx = (int) Math.floor((cx / (TW * 0.5) + cy / (TH * 0.5)) * 0.5 + off);
        int gy = (int) Math.floor((cy / (TH * 0.5) - cx / (TW * 0.5)) * 0.5 + off);
        return (gx >= 0 && gx < WorldMap.SIZE && gy >= 0 && gy < WorldMap.SIZE) ? world.tiles[gx][gy] : null;
    }

    private boolean vis(double gx, double gy) {
        Point2D.Double p = g2s(gx, gy); int m = (int)(130 * zoom);
        return p.x >= -m && p.x <= getWidth() + m && p.y >= -m && p.y <= getHeight() + m;
    }
    private void handleClick(Point p) {
        Tile t = screenToTile(p); if (t == null) return; selectedTile = t;
        if (selectedToBuild != null) {
            BuildingType bt = selectedToBuild;
            if (bt == BuildingType.TOWN_HALL) world.lastEventMessage = "Мэрия может быть только одна!";
            else if (!t.unlocked) world.lastEventMessage = "Клетка за границей города!";
            else if (t.building != null) world.lastEventMessage = "Клетка занята!";
            else if (bt.waterOnly && t.terrain != Tile.Terrain.WATER) world.lastEventMessage = "Нефтевышка ставится ТОЛЬКО на воду!";
            else if (!bt.waterOnly && t.terrain == Tile.Terrain.WATER) world.lastEventMessage = "Строится только на земле!";
            else if (!bt.waterOnly && t.terrain != Tile.Terrain.GRASS) world.lastEventMessage = "Сначала расчистите клетку!";
            else if (world.res.canAfford(bt.costGold, bt.costWood, bt.costStone, bt.costOil)) {
                world.res.spend(bt.costGold, bt.costWood, bt.costStone, bt.costOil);
                t.building = new Building(bt, t.gx, t.gy, false);
                world.floatingTexts.add(new FloatingText("Построено: " + bt.getTitle(), t.gx, t.gy, Color.WHITE));
            } else world.lastEventMessage = "Не хватает ресурсов!";
        }
        if (onSelectionChanged != null) onSelectionChanged.run(); repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int s = 0; s < WorldMap.SIZE * 2 - 1; s++) for (int gx = 0; gx < WorldMap.SIZE; gx++) {
            int gy = s - gx; if (gy >= 0 && gy < WorldMap.SIZE && vis(gx + 0.5, gy + 0.5)) drawTile(g2, world.tiles[gx][gy]);
        }
        for (int s = 0; s < WorldMap.SIZE * 2 - 1; s++) for (int gx = 0; gx < WorldMap.SIZE; gx++) {
            int gy = s - gx; if (gy < 0 || gy >= WorldMap.SIZE || !vis(gx + 0.5, gy + 0.5)) continue;
            Tile t = world.tiles[gx][gy];
            if (t.building != null) drawBld(g2, t.building);
            else if (t.terrain == Tile.Terrain.FOREST) drawTree(g2, t);
            else if (t.terrain == Tile.Terrain.ROCK) drawRock(g2, t);
        }
        if (zoom >= 0.6) { g2.setFont(F_LBL); for (int s = 0; s < WorldMap.SIZE * 2 - 1; s++) for (int gx = 0; gx < WorldMap.SIZE; gx++) {
            int gy = s - gx; if (gy >= 0 && gy < WorldMap.SIZE && world.tiles[gx][gy].building != null && vis(gx + 0.5, gy + 0.5)) drawLbl(g2, world.tiles[gx][gy].building);
        }}
    }

    private Polygon dm(double gx, double gy, double sc) {
        double d = (1 - sc) * 0.5;
        Point2D.Double p0 = g2s(gx+d, gy+d), p1 = g2s(gx+1-d, gy+d), p2 = g2s(gx+1-d, gy+1-d), p3 = g2s(gx+d, gy+1-d);
        return new Polygon(new int[]{(int)p0.x,(int)p1.x,(int)p2.x,(int)p3.x}, new int[]{(int)p0.y,(int)p1.y,(int)p2.y,(int)p3.y}, 4);
    }

    private void drawTile(Graphics2D g2, Tile t) {
        Polygon poly = dm(t.gx, t.gy, 1.0);
        Color c = switch (t.terrain) { case GRASS -> new Color(74,150,70); case FOREST -> new Color(56,125,54); case ROCK -> new Color(115,120,125); case WATER -> new Color(40,122,195); };
        if (!t.unlocked) c = new Color(c.getRed()/3, c.getGreen()/3, c.getBlue()/3);
        g2.setColor(c); g2.fillPolygon(poly); g2.setColor(new Color(255,255,255, t.unlocked ? 22 : 8)); g2.drawPolygon(poly);
        if (t == selectedTile) { g2.setColor(Color.YELLOW); g2.drawPolygon(poly); }
        else if (t == hoveredTile) { g2.setColor(new Color(255,255,255,90)); g2.fillPolygon(poly); }
    }

    private void drawTree(Graphics2D g2, Tile t) {
        Point2D.Double p = g2s(t.gx+0.5, t.gy+0.5); int a = t.unlocked ? 255 : 90;
        g2.setColor(new Color(105,68,38,a)); g2.fillRect((int)(p.x-3*zoom),(int)(p.y-14*zoom),(int)(6*zoom),(int)(14*zoom));
        g2.setColor(new Color(40,135,48,a)); g2.fillOval((int)(p.x-13*zoom),(int)(p.y-30*zoom),(int)(26*zoom),(int)(22*zoom));
    }

    private void drawRock(Graphics2D g2, Tile t) {
        Point2D.Double p = g2s(t.gx+0.5, t.gy+0.5); int a = t.unlocked ? 255 : 90;
        g2.setColor(new Color(145,152,160,a)); g2.fillOval((int)(p.x-12*zoom),(int)(p.y-14*zoom),(int)(24*zoom),(int)(16*zoom));
    }

    private void prism(Graphics2D g2, double gx, double gy, double sc, double hPx, Color c) {
        Polygon b = dm(gx, gy, sc); int h = (int)(hPx * zoom); Polygon t = new Polygon();
        for (int i = 0; i < 4; i++) t.addPoint(b.xpoints[i], b.ypoints[i] - h);
        Polygon lf = new Polygon();
        lf.addPoint(b.xpoints.clone()[3], b.ypoints.clone()[3]);
        lf.addPoint(b.xpoints.clone()[2], b.ypoints.clone()[2]);
        lf.addPoint(t.xpoints.clone()[2], t.ypoints.clone()[2]);
        lf.addPoint(t.xpoints.clone()[3], t.ypoints.clone()[3]);
        Polygon rf = new Polygon();
        rf.addPoint(b.xpoints.clone()[2], b.ypoints.clone()[2]);
        rf.addPoint(b.xpoints.clone()[1], b.ypoints.clone()[1]);
        rf.addPoint(t.xpoints.clone()[1], t.ypoints.clone()[1]);
        rf.addPoint(t.xpoints.clone()[2], t.ypoints.clone()[2]);
        g2.setColor(c.darker()); g2.fillPolygon(lf); g2.setColor(c.darker().darker()); g2.fillPolygon(rf); g2.setColor(c); g2.fillPolygon(t);
    }

    private void drawBld(Graphics2D g2, Building b) {
        double h = b.getVisualHeight(); Point2D.Double p = g2s(b.gx+0.5, b.gy+0.5);
        if (b.type == BuildingType.TOWN_HALL) {
            prism(g2, b.gx, b.gy, 0.86, h, new Color(235,225,200));
            int ry = (int)(p.y - h*zoom), sy = (int)(ry - 34*zoom);
            g2.setColor(Color.WHITE); g2.drawLine((int)p.x, ry, (int)p.x, sy); g2.setColor(Color.RED); g2.fillRect((int)p.x, sy, (int)(13*zoom), (int)(8*zoom));
        } else if (b.type == BuildingType.OIL_RIG) {
            prism(g2, b.gx, b.gy, 0.88, 14, new Color(210,95,30));
            int dy = (int)(p.y - 14*zoom), ty = (int)(p.y - (h+18)*zoom);
            g2.setColor(Color.WHITE); g2.drawLine((int)(p.x-12*zoom), dy, (int)p.x, ty); g2.drawLine((int)(p.x+12*zoom), dy, (int)p.x, ty);
        } else if (b.type == BuildingType.OIL_PUMP) {
            prism(g2, b.gx, b.gy, 0.65, 8, new Color(85,90,95));
            int py = (int)(p.y - (h+6)*zoom); double sw = Math.sin(animTime*4.5)*6*zoom;
            g2.setColor(Color.ORANGE); g2.drawLine((int)(p.x-13*zoom), (int)(py+sw), (int)(p.x+13*zoom), (int)(py-sw));
        } else prism(g2, b.gx, b.gy, 0.78, h, (world.skinManager.active.id.equals("CLASSIC")?b.type.baseColor:world.skinManager.active.r));
        if (b.onFire || b.type == BuildingType.FACTORY || b.type == BuildingType.POWER_PLANT) {
                long t = System.currentTimeMillis() / 120; int dy = (int)(t % 18);
                g2.setColor(b.onFire ? new Color(35, 35, 35, 170) : new Color(235, 240, 245, 130));
                int px=(int)(getWidth()/2+camX+(b.gx-b.gy)*36*zoom), py=(int)(getHeight()/2+camY+(b.gx+b.gy)*18*zoom); g2.fillOval(px - 6 + (int)(Math.sin(t * 0.4) * 4), py - 10 - dy, 12, 10);
            }
            if (b.onFire) {
            int fy = (int)(p.y - h*zoom), fl = (int)(Math.sin(animTime*18)*4*zoom);
            g2.setColor(new Color(255,60,0,210)); g2.fillOval((int)(p.x-12*zoom), fy-18+fl, (int)(24*zoom), (int)(22*zoom));
            g2.setColor(new Color(255,210,40,230)); g2.fillOval((int)(p.x-7*zoom), fy-12-fl, (int)(14*zoom), (int)(15*zoom));
        }
    }

    private void drawLbl(Graphics2D g2, Building b) {
        Point2D.Double p = g2s(b.gx+0.5, b.gy+0.5);
        int y = (int)(p.y - (b.getVisualHeight() + (b.type == BuildingType.TOWN_HALL ? 42 : 20)) * zoom);
        String txt = (!b.isBuilt() ? Lang.t("[Стройка: ", "[Build: ") + b.getBuildPercent() + "%] " : (b.onFire ? Lang.t("[ПОЖАР! ", "[FIRE! ")+(int)b.fireProgress+"%] " : "") + b.type.getTitle() + " [Ур." + b.level + "]");
        int w = g2.getFontMetrics().stringWidth(txt) + 12, x = (int)p.x - w/2;
        g2.setColor(new Color(18,22,30,215)); g2.fillRoundRect(x, y-18, w, 18, 8, 8);
        g2.setColor(Color.WHITE); g2.drawString(txt, x+6, y-5);
                    Tile hov = hoveredTile != null ? hoveredTile : selectedTile;
        if (hov != null && hov.building != null) {
            BuildingType bt = hov.building.type;
            if (bt == BuildingType.FIRE_STATION || bt == BuildingType.RESCUE_SERVICE || bt == BuildingType.POLICE_STATION || bt == BuildingType.CLINIC || bt == BuildingType.HOSPITAL) {
                double rad = 4.0 + hov.building.level;
                Point cPt = new Point((int)(getWidth()/2 + camX + (hov.gx - hov.gy) * 36 * zoom), (int)(getHeight()/2 + camY + (hov.gx + hov.gy) * 18 * zoom + 18 * zoom));
                int rx = (int)(rad * 36 * zoom), ry = (int)(rad * 18 * zoom);
                g2.setColor(new Color(80, 190, 255, 55)); g2.fillOval(cPt.x - rx, cPt.y - ry, rx * 2, ry * 2);
                g2.setColor(new Color(80, 190, 255, 190)); g2.drawOval(cPt.x - rx, cPt.y - ry, rx * 2, ry * 2);
            }
        }
        ResourceManager r = world.res;
        int gSec = Math.max(0, 45 - (int)world.gemTimer);
        String s1 = Lang.isEn
            ? String.format("Gold: %.0f (+%.1f/s) | Wood: %.0f (+%.1f/s) | Stone: %.0f (+%.1f/s) | Food: %.0f (%+.1f/s) | Oil: %.0f (%+.1f/s) | Pop: %d/%d | Left: %d | Gems: %d (%ds)", r.gold, r.goldRate, r.wood, r.woodRate, r.stone, r.stoneRate, r.food, r.foodRate, r.oil, r.oilRate, r.population, r.maxPopulation, world.departedCitizens, r.gems, gSec)
            : String.format("Золото: %.0f (+%.1f/с) | Дерево: %.0f (+%.1f/с) | Камень: %.0f (+%.1f/с) | Еда: %.0f (%+.1f/с) | Нефть: %.0f (%+.1f/с) | Жители: %d/%d | Улетели: %d | Изумруды: %d (%dс)", r.gold, r.goldRate, r.wood, r.woodRate, r.stone, r.stoneRate, r.food, r.foodRate, r.oil, r.oilRate, r.population, r.maxPopulation, world.departedCitizens, r.gems, gSec);
        String s2 = String.format("[%s | %02d.%02d.%04d]  %s", Version.CURRENT, world.day, world.month, world.year, world.lastEventMessage);
        g2.setColor(new Color(20, 26, 36, 225)); g2.fillRect(10, 10, 920, 28);
        g2.setColor(new Color(28, 36, 48, 225)); g2.fillRect(10, 38, 920, 24);
        g2.setColor(new Color(70, 85, 110)); g2.drawRect(10, 10, 920, 28); g2.drawRect(10, 38, 920, 24);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13)); g2.setColor(Color.WHITE); g2.drawString(s1, 18, 29);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12)); g2.setColor(new Color(255, 220, 110)); g2.drawString(s2, 18, 54);
    }
}
