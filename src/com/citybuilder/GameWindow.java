package com.citybuilder;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class GameWindow extends JFrame {
    private final WorldMap world = new WorldMap();
    private final GamePanel gamePanel;
    private final JLabel lblRes = new JLabel(" "); private final JLabel lblStatus = new JLabel(" ");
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
        JPanel top = new JPanel(new BorderLayout(0, 4)); top.setBackground(new Color(28, 34, 44)); top.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblRes.setForeground(Color.WHITE); lblRes.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblStatus.setForeground(new Color(255, 220, 110));
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); ctrl.setOpaque(false);
        JButton bA = new JButton("Достижения / Ach"); bA.addActionListener(e -> { String m=""; for(var x:world.achievements.list) m+=(x.unlocked?"[OK] ":"[ ] ")+x.getName()+" (+"+x.rewardGold+"g)\n"; JOptionPane.showMessageDialog(this,m); }); ctrl.add(bA);
        JButton bL = new JButton("Обновления / Log"); bL.addActionListener(e -> JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(AchievementsAndLog.getChangelogText(),16,45)))); ctrl.add(bL);
        JButton bLang = new JButton("RU / EN"); bLang.addActionListener(e -> { Lang.isEn = !Lang.isEn; rebuildBottom(); refreshInspector(); updateTop(); }); ctrl.add(bLang);
        btnExp = new JButton("Расширить / Expand (" + world.expansionCost + ")"); btnExp.addActionListener(e -> { world.expandTerritory(); btnExp.setText("Расширить / Expand (" + world.expansionCost + ")"); }); ctrl.add(btnExp);
        for (int sp : new int[]{0,1,2,5}) { JButton b = new JButton(sp==0?"||":sp+"x"); b.addActionListener(e -> speed=sp); ctrl.add(b); }
        JPanel bot = new JPanel(new BorderLayout()); bot.setOpaque(false); bot.add(lblStatus, BorderLayout.WEST); bot.add(ctrl, BorderLayout.EAST);
        JPanel lc=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); lc.setOpaque(false);
        JButton bSk=new JButton("Скины / Skins"); bSk.setBackground(new Color(210,85,140)); bSk.setForeground(Color.WHITE);
        bSk.addActionListener(e->{ JPanel p=new JPanel(new GridLayout(0,1,5,5)); p.add(new JLabel(Lang.t("Изумруды: ","Gems: ")+world.res.gems));
            JButton ex=new JButton(Lang.t("10 000 золота -> +1 Изумруд","10,000 Gold -> +1 Gem")); ex.addActionListener(ev->{if(world.res.gold>=10000){world.res.gold-=10000;world.res.gems++;SwingUtilities.getWindowAncestor(ex).dispose();}}); p.add(ex);
            for(var sk:world.skinManager.skins){ JButton sb=new JButton(sk.name()+(sk.ok?" [OK]":" ("+sk.price+" Gems)")); sb.setBackground(sk.r); sb.setForeground(Color.WHITE);
                sb.addActionListener(ev->{if(sk.ok)world.skinManager.active=sk; else if(world.res.gems>=sk.price){world.res.gems-=sk.price;sk.ok=true;world.skinManager.active=sk;} gamePanel.repaint(); SwingUtilities.getWindowAncestor(sb).dispose();}); p.add(sb); }
            JOptionPane.showMessageDialog(this,p,"Skin Shop",JOptionPane.PLAIN_MESSAGE); }); lc.add(bSk);
        JButton bSv=new JButton("Save"); bSv.addActionListener(e->SaveManager.save(world)); lc.add(bSv);
        JButton bLd=new JButton("Load"); bLd.addActionListener(e->{SaveManager.load(world);refreshInspector();gamePanel.repaint();}); lc.add(bLd);
        bot.add(lc,BorderLayout.CENTER); top.add(lblRes, BorderLayout.NORTH); top.add(bot, BorderLayout.SOUTH); return top;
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
