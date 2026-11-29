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
        JButton bSk=new JButton("Магазин скинов / Skins", new Icon() {
            public int getIconWidth() { return 22; }
            public int getIconHeight() { return 22; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(18, 65, 165)); g2.fillRoundRect(x, y, 22, 22, 6, 6);
                g2.setColor(Color.BLACK); g2.fillRect(x+4, y+7, 14, 12);
                g2.setColor(Color.WHITE); g2.fillRect(x+5, y+8, 12, 10);
                g2.setStroke(new BasicStroke(2f)); g2.drawArc(x+7, y+3, 8, 8, 0, 180);
                g2.setColor(new Color(65, 165, 75)); g2.fillRect(x+3, y+11, 16, 4);
                g2.setColor(Color.BLACK); g2.drawRect(x+3, y+11, 16, 4);
                g2.dispose();
            }
        });
        bSk.setBackground(new Color(210,85,140)); bSk.setForeground(Color.WHITE);
        bSk.addActionListener(e->{ JPanel p=new JPanel(new GridLayout(0,1,5,5)); p.add(new JLabel(Lang.t("Изумруды: ","Gems: ")+world.res.gems));
            JButton ex=new JButton(Lang.t("10 000 золота -> +1 Изумруд","10,000 Gold -> +1 Gem")); ex.addActionListener(ev->{if(world.res.gold>=10000){world.res.gold-=10000;world.res.gems++;SwingUtilities.getWindowAncestor(ex).dispose();}}); p.add(ex);
            for(var sk:world.skinManager.skins){ JButton sb=new JButton(sk.name()+(sk.ok?" [OK]":" ("+sk.price+" Gems)")); sb.setBackground(sk.r); sb.setForeground(Color.WHITE);
                sb.addActionListener(ev->{if(sk.ok)world.skinManager.active=sk; else if(world.res.gems>=sk.price){world.res.gems-=sk.price;sk.ok=true;world.skinManager.active=sk;} gamePanel.repaint(); SwingUtilities.getWindowAncestor(sb).dispose();}); p.add(sb); }
            JOptionPane.showMessageDialog(this,p,"Skin Shop",JOptionPane.PLAIN_MESSAGE); }); lc.add(bSk);
        JButton bTr=new JButton(Lang.t("Биржа","Trade")); bTr.setBackground(new Color(45,145,95)); bTr.setForeground(Color.WHITE);
        bTr.addActionListener(e->{ JPanel p=new JPanel(new GridLayout(0,1,5,5));
            p.add(new JLabel(Lang.t("Смена курса через: ","Next rate in: ") + Math.max(0, 60 - (int)world.marketTimer) + "s"));
            JButton sW=new JButton(Lang.t("Продать 100 дерева -> +"+world.pWood+" з.","Sell 100 wood -> +"+world.pWood+"g")); sW.addActionListener(ev->{if(world.res.wood>=100){world.res.wood-=100;world.res.gold+=world.pWood;}}); p.add(sW);
            JButton sS=new JButton(Lang.t("Продать 100 камня -> +"+world.pStone+" з.","Sell 100 stone -> +"+world.pStone+"g")); sS.addActionListener(ev->{if(world.res.stone>=100){world.res.stone-=100;world.res.gold+=world.pStone;}}); p.add(sS);
            JButton sO=new JButton(Lang.t("Продать 50 нефти -> +"+world.pOil+" з.","Sell 50 oil -> +"+world.pOil+"g")); sO.addActionListener(ev->{if(world.res.oil>=50){world.res.oil-=50;world.res.gold+=world.pOil;}}); p.add(sO);
            JButton bF=new JButton(Lang.t("Купить 100 еды за "+world.pFood+" з.","Buy 100 food for "+world.pFood+"g")); bF.addActionListener(ev->{if(world.res.gold>=world.pFood){world.res.gold-=world.pFood;world.res.food+=100;}}); p.add(bF);
            JOptionPane.showMessageDialog(this,p,Lang.t("Биржа (курс раз в 1 мин)","Trade Exchange (1m rates)"),JOptionPane.PLAIN_MESSAGE); }); lc.add(bTr);
        JButton bMp=new JButton(Lang.t("Серверы","Servers")); bMp.setBackground(new Color(125,75,185)); bMp.setForeground(Color.WHITE);
        bMp.addActionListener(e->{ JPanel p=new JPanel(new GridLayout(0,1,5,5));
            p.add(new JLabel("Статус: " + NetMultiplayer.peerInfo));
            for (String srv : NetMultiplayer.getServers()) {
                java.util.List<String> sp = Arrays.asList(srv.split(";"));
                JButton sb = new JButton(Lang.t("Войти: ","Join: ") + sp.get(0) + " (" + sp.get(1) + ")");
                sb.addActionListener(ev -> NetMultiplayer.joinHost(sp.get(1), world)); p.add(sb);
            }
            JButton hostBtn=new JButton(Lang.t("Создать свой сервер (в игре)","Host Server in Game"));
            hostBtn.addActionListener(ev->{ String pStr=JOptionPane.showInputDialog(this,Lang.t("Порт сервера (по умолчанию 25565):","Server port (default 25565):"),"25565"); if(pStr!=null){ int pt=Integer.parseInt(pStr.trim()); DedicatedServer.startAsync(pt); NetMultiplayer.joinHost("127.0.0.1:"+pt,world); } }); p.add(hostBtn);
            JButton add=new JButton(Lang.t("+ Добавить сервер сообщества","+ Add Community Server"));
            add.addActionListener(ev->{ String nm=JOptionPane.showInputDialog(this,"Название сервера:"); String ip=JOptionPane.showInputDialog(this,"IP:Порт (напр. 192.168.1.5:25565):"); if(nm!=null&&ip!=null) NetMultiplayer.addServer(nm+";"+ip); }); p.add(add);
            JButton g1=new JButton(Lang.t("Отправить на сервер +200 золота","Send +200 Gold")); g1.addActionListener(ev->{if(NetMultiplayer.active&&world.res.gold>=200){world.res.gold-=200;NetMultiplayer.sendGift("GOLD",200);}}); p.add(g1);
            JOptionPane.showMessageDialog(this,p,Lang.t("Серверы сообщества (запуск: citybuilder25d --server 25565)","Community Servers"),JOptionPane.PLAIN_MESSAGE); }); lc.add(bMp);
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

    private void updateTop() {}
}
