package com.citybuilder;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class GameWindow extends JFrame {
    private final WorldMap world = new WorldMap();
    private final GamePanel gamePanel;
    private final JLabel lblRes = new JLabel(), lblStatus = new JLabel();
    private final JPanel inspector = new JPanel();
    private int speed = 1;

    public GameWindow() {
        setTitle(Version.TITLE); setSize(1340, 840); setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout());
        gamePanel = new GamePanel(world, this::refreshInspector);
        add(gamePanel, BorderLayout.CENTER); add(createTop(), BorderLayout.NORTH); add(createBottom(), BorderLayout.SOUTH);
        inspector.setPreferredSize(new Dimension(290, 0)); inspector.setBackground(new Color(30, 36, 46));
        inspector.setBorder(new EmptyBorder(12, 12, 12, 12)); inspector.setLayout(new BoxLayout(inspector, BoxLayout.Y_AXIS));
        add(inspector, BorderLayout.EAST);
        new javax.swing.Timer(50, e -> { if (speed > 0) { world.tick(0.05 * speed); gamePanel.updateAnimation(0.05); } updateTop(); gamePanel.repaint(); }).start();
        refreshInspector();
    }

    private JPanel createTop() {
        JPanel top = new JPanel(new BorderLayout()); top.setBackground(new Color(28, 34, 44)); top.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblRes.setForeground(Color.WHITE); lblRes.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblStatus.setForeground(new Color(255, 220, 110));
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); ctrl.setOpaque(false);
        JButton exp = new JButton("Расширить город (" + world.expansionCost + " з.)");
        exp.setBackground(new Color(46, 139, 87)); exp.setForeground(Color.WHITE);
        exp.addActionListener(e -> { world.expandTerritory(); exp.setText("Расширить город (" + world.expansionCost + " з.)"); });
        ctrl.add(exp);
        for (int sp : new int[]{0, 1, 2, 5}) { JButton b = new JButton(sp == 0 ? "Пауза" : sp + "x"); b.addActionListener(e -> speed = sp); ctrl.add(b); }
        top.add(lblRes, BorderLayout.CENTER); top.add(ctrl, BorderLayout.EAST); top.add(lblStatus, BorderLayout.SOUTH);
        return top;
    }

    private JPanel createBottom() {
        JPanel cont = new JPanel(new BorderLayout()); JTabbedPane tabs = new JTabbedPane(); Map<String, JPanel> cats = new LinkedHashMap<>();
        for (BuildingType bt : BuildingType.values()) {
            if (bt == BuildingType.TOWN_HALL) continue;
            cats.computeIfAbsent(bt.category, k -> { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)); p.setBackground(new Color(34, 40, 50)); return p; });
            JButton b = new JButton("<html><center><b>" + bt.title + (bt.waterOnly ? " [Вода]" : "") + "</b><br><small>" + bt.costGold + "з " + bt.costWood + "д " + bt.costStone + "к</small></center></html>");
            b.setPreferredSize(new Dimension(155, 48)); b.setBackground(bt.waterOnly ? new Color(35, 75, 110) : new Color(50, 58, 72)); b.setForeground(Color.WHITE);
            b.addActionListener(e -> { gamePanel.selectedToBuild = bt; world.lastEventMessage = "Стройка: " + bt.title; });
            cats.get(bt.category).add(b);
        }
        cats.forEach(tabs::addTab);
        JButton cancel = new JButton("Выбор / Расчистка"); cancel.setBackground(new Color(165, 65, 65)); cancel.setForeground(Color.WHITE);
        cancel.addActionListener(e -> gamePanel.selectedToBuild = null);
        cont.add(tabs, BorderLayout.CENTER); cont.add(cancel, BorderLayout.EAST);
        return cont;
    }

    private void refreshInspector() {
        inspector.removeAll(); Tile t = gamePanel.selectedTile;
        if (t != null && t.building != null) {
            Building b = t.building;
            JLabel l = new JLabel("<html><b>" + b.type.title + "</b> (Ур. " + b.level + "/" + b.type.maxLevel + ")<br><br>" + b.type.description + "</html>");
            l.setForeground(Color.WHITE); inspector.add(l); inspector.add(Box.createVerticalStrut(10));
            if (b.onFire) {
                JButton ex = new JButton("Потушить пожар (-25 з.)");
                ex.setBackground(new Color(220, 50, 30)); ex.setForeground(Color.WHITE);
                ex.addActionListener(e -> { if (world.res.gold >= 25) { world.res.gold -= 25; b.onFire = false; b.fireProgress = 0; refreshInspector(); } });
                inspector.add(ex); inspector.add(Box.createVerticalStrut(8));
            }
            if (b.level < b.type.maxLevel) {
                int ug = b.getUpgradeGold(), uw = b.getUpgradeWood(), us = b.getUpgradeStone(), uo = b.getUpgradeOil();
                JButton up = new JButton("Улучшить (" + ug + "з " + uw + "д " + us + "к)");
                up.setBackground(new Color(46, 139, 87)); up.setForeground(Color.WHITE);
                up.addActionListener(e -> {
                    if (b.type != BuildingType.TOWN_HALL && b.level >= world.getTownHallLevel()) { world.lastEventMessage = "Сначала улучшите Мэрию!"; return; }
                    if (world.res.canAfford(ug, uw, us, uo)) { world.res.spend(ug, uw, us, uo); b.level++; refreshInspector(); }
                    else world.lastEventMessage = "Не хватает ресурсов!";
                });
                inspector.add(up);
            }
        } else if (t != null && (t.terrain == Tile.Terrain.FOREST || t.terrain == Tile.Terrain.ROCK)) {
            JButton cl = new JButton(t.terrain == Tile.Terrain.FOREST ? "Срубить дерево (-10з -> +35д)" : "Расколоть камень (-15з -> +30к)");
            cl.setBackground(new Color(65, 145, 75)); cl.setForeground(Color.WHITE);
            cl.addActionListener(e -> { world.clearObstacle(t); refreshInspector(); });
            inspector.add(cl);
        }
        inspector.revalidate(); inspector.repaint();
    }

    private void updateTop() {
        ResourceManager r = world.res;
        lblRes.setText(String.format("Золото: %.0f (+%.1f) | Дерево: %.0f (+%.1f) | Камень: %.0f (+%.1f) | Еда: %.0f (%+.1f) | Нефть: %.0f (%+.1f) | Жители: %d/%d",
                r.gold, r.goldRate, r.wood, r.woodRate, r.stone, r.stoneRate, r.food, r.foodRate, r.oil, r.oilRate, r.population, r.maxPopulation));
        lblStatus.setText(String.format("[%s | Дата: %02d.%02d.%04d]  %s", Version.CURRENT, world.day, world.month, world.year, world.lastEventMessage));
    }
}
