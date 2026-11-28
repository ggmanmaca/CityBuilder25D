package com.citybuilder;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class GameWindow extends JFrame {
    private final WorldMap world = new WorldMap();
    private final GamePanel gamePanel;
    private final JLabel lblRes = new JLabel(), lblStatus = new JLabel();
    private final JPanel inspector = new JPanel(), bottomWrap = new JPanel(new BorderLayout());
    private JButton btnExp;
    private int speed = 1;

    public GameWindow() {
        setTitle(Version.TITLE); setSize(1340, 840); setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout());
        gamePanel = new GamePanel(world, this::refreshInspector);
        add(gamePanel, BorderLayout.CENTER); add(createTop(), BorderLayout.NORTH);
        rebuildBottom(); add(bottomWrap, BorderLayout.SOUTH);
        inspector.setPreferredSize(new Dimension(295, 0)); inspector.setBackground(new Color(30, 36, 46));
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

        JButton btnAch = new JButton(Lang.t("Достижения", "Achievements"));
        btnAch.setBackground(new Color(185, 135, 35)); btnAch.setForeground(Color.WHITE);
        btnAch.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            for (AchievementsAndLog.Ach a : world.achievements.list)
                sb.append(a.unlocked ? "[OK] " : "[  ] ").append(a.getName()).append(" (+").append(a.rewardGold).append("g) — ").append(a.getDesc()).append("\n");
            JOptionPane.showMessageDialog(this, sb.toString(), Lang.t("Достижения", "Achievements"), JOptionPane.INFORMATION_MESSAGE);
        });
        ctrl.add(btnAch);

        JButton btnLog = new JButton(Lang.t("Обновления", "Changelog"));
        btnLog.setBackground(new Color(95, 75, 145)); btnLog.setForeground(Color.WHITE);
        btnLog.addActionListener(e -> {
            JTextArea ta = new JTextArea(AchievementsAndLog.getChangelogText(), 20, 52); ta.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(ta), Lang.t("История обновлений", "Update Changelog"), JOptionPane.INFORMATION_MESSAGE);
        });
        ctrl.add(btnLog);

        JButton bAch = new JButton(Lang.t("Достижения", "Achievements")); bAch.setBackground(new Color(185,135,35)); bAch.setForeground(Color.WHITE); bAch.addActionListener(e -> { StringBuilder sb = new StringBuilder(); for (AchievementsAndLog.Ach a : world.achievements.list) sb.append(a.unlocked ? "[OK] " : "[  ] ").append(a.getName()).append(" (+").append(a.rewardGold).append("g) — ").append(a.getDesc()).append("\n"); JOptionPane.showMessageDialog(this, sb.toString(), Lang.t("Достижения", "Achievements"), 1); }); ctrl.add(bAch);
        JButton bLog = new JButton(Lang.t("Обновления", "Changelog")); bLog.setBackground(new Color(95,75,145)); bLog.setForeground(Color.WHITE); bLog.addActionListener(e -> { JTextArea ta = new JTextArea(AchievementsAndLog.getChangelogText(), 18, 48); ta.setEditable(false); JOptionPane.showMessageDialog(this, new JScrollPane(ta), Lang.t("Обновления", "Changelog"), 1); }); ctrl.add(bLog);
        JButton btnLang = new JButton("RU / EN");
        btnLang.setBackground(new Color(65, 95, 145)); btnLang.setForeground(Color.WHITE); btnLang.setFocusPainted(false);
        btnLang.addActionListener(e -> {
            Lang.isEn = !Lang.isEn;
            btnExp.setText(Lang.t("Расширить город (", "Expand city (") + world.expansionCost + Lang.t(" з.)", "g)"));
            rebuildBottom(); refreshInspector(); updateTop(); gamePanel.repaint();
        });
        ctrl.add(btnLang);

        btnExp = new JButton(Lang.t("Расширить город (", "Expand city (") + world.expansionCost + Lang.t(" з.)", "g)"));
        btnExp.setBackground(new Color(46, 139, 87)); btnExp.setForeground(Color.WHITE); btnExp.setFocusPainted(false);
        btnExp.addActionListener(e -> { world.expandTerritory(); btnExp.setText(Lang.t("Расширить город (", "Expand city (") + world.expansionCost + Lang.t(" з.)", "g)")); });
        ctrl.add(btnExp);

        for (int sp : new int[]{0, 1, 2, 5}) { JButton b = new JButton(sp == 0 ? "||" : sp + "x"); b.addActionListener(e -> speed = sp); ctrl.add(b); }
        top.add(lblRes, BorderLayout.CENTER); top.add(ctrl, BorderLayout.EAST); top.add(lblStatus, BorderLayout.SOUTH);
        return top;
    }

    private void rebuildBottom() {
        bottomWrap.removeAll();
        JTabbedPane tabs = new JTabbedPane(); Map<String, JPanel> cats = new LinkedHashMap<>();
        for (BuildingType bt : BuildingType.values()) {
            if (bt == BuildingType.TOWN_HALL) continue;
            cats.computeIfAbsent(bt.getCat(), k -> { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)); p.setBackground(new Color(34, 40, 50)); return p; });
            String tag = bt.waterOnly ? Lang.t(" [Вода]", " [Water]") : "";
            String cost = bt.costGold + Lang.t("з ", "g ") + bt.costWood + Lang.t("д ", "w ") + bt.costStone + Lang.t("к", "s");
            JButton b = new JButton("<html><center><b>" + bt.getTitle() + tag + "</b><br><small>" + cost + "</small></center></html>");
            b.setPreferredSize(new Dimension(160, 48)); b.setBackground(bt.waterOnly ? new Color(35, 75, 110) : new Color(50, 58, 72)); b.setForeground(Color.WHITE);
            b.addActionListener(e -> { gamePanel.selectedToBuild = bt; world.lastEventMessage = Lang.t("Стройка: ", "Building: ") + bt.getTitle(); });
            cats.get(bt.getCat()).add(b);
        }
        cats.forEach(tabs::addTab);
        JButton cancel = new JButton(Lang.t("Выбор / Расчистка", "Select / Clear")); cancel.setBackground(new Color(165, 65, 65)); cancel.setForeground(Color.WHITE);
        cancel.addActionListener(e -> gamePanel.selectedToBuild = null);
        bottomWrap.add(tabs, BorderLayout.CENTER); bottomWrap.add(cancel, BorderLayout.EAST);
        bottomWrap.revalidate(); bottomWrap.repaint();
    }

    private void refreshInspector() {
        inspector.removeAll(); Tile t = gamePanel.selectedTile;
        if (t != null && t.building != null) {
            Building b = t.building;
            JLabel l = new JLabel("<html><b>" + b.type.getTitle() + "</b> (" + Lang.t("Ур. ", "Lv. ") + b.level + "/" + b.type.maxLevel + ")<br><br>" + b.type.getDesc() + "</html>");
            l.setForeground(Color.WHITE); inspector.add(l); inspector.add(Box.createVerticalStrut(10));
            if (b.onFire) {
                JButton ex = new JButton(Lang.t("Потушить пожар (-25 з.)", "Extinguish fire (-25g)"));
                ex.setBackground(new Color(220, 50, 30)); ex.setForeground(Color.WHITE);
                ex.addActionListener(e -> { if (world.res.gold >= 25) { world.res.gold -= 25; b.onFire = false; b.fireProgress = 0; refreshInspector(); } });
                inspector.add(ex); inspector.add(Box.createVerticalStrut(8));
            }
            if (b.level < b.type.maxLevel) {
                int ug = b.getUpgradeGold(), uw = b.getUpgradeWood(), us = b.getUpgradeStone(), uo = b.getUpgradeOil();
                JButton up = new JButton(Lang.t("Улучшить (", "Upgrade (") + ug + Lang.t("з ", "g ") + uw + Lang.t("д ", "w ") + us + Lang.t("к)", "s)"));
                up.setBackground(new Color(46, 139, 87)); up.setForeground(Color.WHITE);
                up.addActionListener(e -> {
                    if (b.type != BuildingType.TOWN_HALL && b.level >= world.getTownHallLevel()) { world.lastEventMessage = Lang.t("Сначала улучшите Мэрию!", "Upgrade Town Hall first!"); return; }
                    if (world.res.canAfford(ug, uw, us, uo)) { world.res.spend(ug, uw, us, uo); b.level++; refreshInspector(); }
                    else world.lastEventMessage = Lang.t("Не хватает ресурсов!", "Not enough resources!");
                });
                inspector.add(up);
            }
        } else if (t != null && (t.terrain == Tile.Terrain.FOREST || t.terrain == Tile.Terrain.ROCK)) {
            JButton cl = new JButton(t.terrain == Tile.Terrain.FOREST ? Lang.t("Срубить дерево (-10з -> +35д)", "Chop tree (-10g -> +35w)") : Lang.t("Расколоть камень (-15з -> +30к)", "Mine rock (-15g -> +30s)"));
            cl.setBackground(new Color(65, 145, 75)); cl.setForeground(Color.WHITE);
            cl.addActionListener(e -> { world.clearObstacle(t); refreshInspector(); });
            inspector.add(cl);
        }
        inspector.revalidate(); inspector.repaint();
    }

    private void updateTop() {
        ResourceManager r = world.res;
        if (Lang.isEn) {
            lblRes.setText(String.format("Gold: %.0f (+%.1f) | Wood: %.0f (+%.1f) | Stone: %.0f (+%.1f) | Food: %.0f (%+.1f) | Oil: %.0f (%+.1f) | Pop: %d/%d | Left: %d | Left: %d",
                    r.gold, r.goldRate, r.wood, r.woodRate, r.stone, r.stoneRate, r.food, r.foodRate, r.oil, r.oilRate, r.population, r.maxPopulation, world.departedCitizens));
            lblStatus.setText(String.format("[%s | Date: %02d.%02d.%04d]  %s", Version.CURRENT, world.day, world.month, world.year, world.lastEventMessage));
        } else {
            lblRes.setText(String.format("Золото: %.0f (+%.1f) | Дерево: %.0f (+%.1f) | Камень: %.0f (+%.1f) | Еда: %.0f (%+.1f) | Нефть: %.0f (%+.1f) | Жители: %d/%d | Улетели: %d | Улетели: %d",
                    r.gold, r.goldRate, r.wood, r.woodRate, r.stone, r.stoneRate, r.food, r.foodRate, r.oil, r.oilRate, r.population, r.maxPopulation, world.departedCitizens));
            lblStatus.setText(String.format("[%s | Дата: %02d.%02d.%04d]  %s", Version.CURRENT, world.day, world.month, world.year, world.lastEventMessage));
        }
    }
}
