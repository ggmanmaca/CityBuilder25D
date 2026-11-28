package com.citybuilder.android;
import android.app.Activity;
import android.graphics.Color;
import android.os.*;
import android.view.Gravity;
import android.widget.*;
import com.citybuilder.*;

public class MainActivity extends Activity {
    private final WorldMap world = new WorldMap();
    private GameView gameView;
    private TextView txtTop, txtAction;
    private Button btnAction;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout root = new FrameLayout(this);
        gameView = new GameView(this, world, this::refreshActionBar);
        root.addView(gameView);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setBackgroundColor(Color.argb(215, 24, 30, 40)); topBar.setPadding(16, 10, 16, 10);
        txtTop = new TextView(this); txtTop.setTextColor(Color.WHITE); txtTop.setTextSize(13f);
        Button btnExp = new Button(this); btnExp.setText("+Земля (" + world.expansionCost + "з)");
        btnExp.setOnClickListener(v -> { world.expandTerritory(); btnExp.setText("+Земля (" + world.expansionCost + "з)"); });
        topBar.addView(txtTop, new LinearLayout.LayoutParams(0, -2, 1f)); topBar.addView(btnExp);
        root.addView(topBar, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));

        LinearLayout bottomWrap = new LinearLayout(this); bottomWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout actionBar = new LinearLayout(this); actionBar.setBackgroundColor(Color.argb(220, 35, 42, 54)); actionBar.setPadding(16, 6, 16, 6);
        txtAction = new TextView(this); txtAction.setTextColor(Color.YELLOW); txtAction.setTextSize(12f);
        btnAction = new Button(this); btnAction.setVisibility(Button.GONE);
        actionBar.addView(txtAction, new LinearLayout.LayoutParams(0, -2, 1f)); actionBar.addView(btnAction);

        HorizontalScrollView scroll = new HorizontalScrollView(this); scroll.setBackgroundColor(Color.argb(230, 20, 25, 34));
        LinearLayout buildRow = new LinearLayout(this);
        Button btnMode = new Button(this); btnMode.setText("Выбор / Расчистка");
        btnMode.setOnClickListener(v -> { gameView.selectedToBuild = null; refreshActionBar(); });
        buildRow.addView(btnMode);

        for (BuildingType bt : BuildingType.values()) {
            if (bt == BuildingType.TOWN_HALL) continue;
            Button b = new Button(this);
            b.setText(bt.getTitle() + (bt.waterOnly ? " [Вода]" : "") + "\n" + bt.costGold + "з " + bt.costWood + "д");
            b.setTextSize(11f);
            b.setOnClickListener(v -> { gameView.selectedToBuild = bt; txtAction.setText("Стройка: " + bt.getTitle()); btnAction.setVisibility(Button.GONE); });
            buildRow.addView(b);
        }
        scroll.addView(buildRow);
        bottomWrap.addView(actionBar); bottomWrap.addView(scroll);
        root.addView(bottomWrap, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        setContentView(root);

        Handler h = new Handler(Looper.getMainLooper());
        h.post(new Runnable() {
            @Override public void run() {
                world.tick(0.05); gameView.updateAnim(0.05f);
                ResourceManager r = world.res;
                txtTop.setText(String.format("[%s | %02d.%02d.%04d] З:%.0f Д:%.0f К:%.0f Е:%.0f Н:%.0f Ж:%d/%d",
                        Version.CURRENT, world.day, world.month, world.year, r.gold, r.wood, r.stone, r.food, r.oil, r.population, r.maxPopulation));
                h.postDelayed(this, 50);
            }
        });
    }

    private void refreshActionBar() {
        Tile t = gameView.selectedTile; btnAction.setVisibility(Button.GONE);
        if (t == null) { txtAction.setText(world.lastEventMessage); return; }
        if (t.building != null) {
            Building b = t.building;
            txtAction.setText(b.type.getTitle() + " [Ур." + b.level + "/" + b.type.maxLevel + "]");
            if (b.onFire) {
                btnAction.setText("Потушить (-25з)"); btnAction.setVisibility(Button.VISIBLE);
                btnAction.setOnClickListener(v -> { if (world.res.gold >= 25) { world.res.gold -= 25; b.onFire = false; b.fireProgress = 0; refreshActionBar(); } });
            } else if (b.level < b.type.maxLevel) {
                int ug = b.getUpgradeGold(), uw = b.getUpgradeWood(), us = b.getUpgradeStone(), uo = b.getUpgradeOil();
                btnAction.setText("Улучшить (" + ug + "з " + uw + "д)"); btnAction.setVisibility(Button.VISIBLE);
                btnAction.setOnClickListener(v -> {
                    if (b.type != BuildingType.TOWN_HALL && b.level >= world.getTownHallLevel()) { txtAction.setText("Сначала улучшите Мэрию!"); return; }
                    if (world.res.canAfford(ug, uw, us, uo)) { world.res.spend(ug, uw, us, uo); b.level++; refreshActionBar(); }
                });
            }
        } else if (t.terrain == Tile.Terrain.FOREST || t.terrain == Tile.Terrain.ROCK) {
            txtAction.setText(t.terrain == Tile.Terrain.FOREST ? "Лес (10з -> +35д)" : "Камень (15з -> +30к)");
            btnAction.setText("Расчистить"); btnAction.setVisibility(Button.VISIBLE);
            btnAction.setOnClickListener(v -> { world.clearObstacle(t); refreshActionBar(); });
        } else txtAction.setText(world.lastEventMessage);
    }
}
