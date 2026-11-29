package com.citybuilder;
import java.util.*;

public class AchievementsAndLog {
    public static class Ach {
        public final String id, nameRu, nameEn, descRu, descEn;
        public final int rewardGold;
        public boolean unlocked = false;
        public Ach(String id, String nameRu, String nameEn, String descRu, String descEn, int rewardGold) {
            this.id = id; this.nameRu = nameRu; this.nameEn = nameEn; this.descRu = descRu; this.descEn = descEn; this.rewardGold = rewardGold;
        }
        public String getName() { return Lang.isEn ? nameEn : nameRu; }
        public String getDesc() { return Lang.isEn ? descEn : descRu; }
    }

    public final List<Ach> list = new ArrayList<>();
    public AchievementsAndLog() {
        list.add(new Ach("FIRST_BUILD", "Первая стройка", "First Construction", "Постройте любое первое здание.", "Build your first building.", 100));
        list.add(new Ach("POP_100", "Растущий посёлок", "Growing Town", "Достигните 100 жителей.", "Reach 100 citizens.", 250));
        list.add(new Ach("POP_500", "Мегаполис", "Metropolis", "Достигните 500 жителей.", "Reach 500 citizens.", 1000));
        list.add(new Ach("GOLD_5K", "Казначей", "Treasurer", "Накопите 5 000 золота в казне.", "Accumulate 5,000 gold.", 500));
        list.add(new Ach("OIL_BARON", "Нефтяной магнат", "Oil Tycoon", "Постройте морскую Нефтевышку.", "Build an Offshore Oil Rig.", 600));
        list.add(new Ach("FIRE_SAFE", "Огнеборец", "Firefighter", "Потушите пожар в городе.", "Extinguish a fire in the city.", 300));
        list.add(new Ach("WONDER", "Архитектор чудес", "Wonder Architect", "Постройте Статую Основателя или Библиотеку.", "Build Founder Statue or Grand Library.", 800));
        list.add(new Ach("EXPAND", "Завоеватель земель", "Land Expander", "Расширьте границы города.", "Expand city borders.", 200));
    }

    public void unlock(String id, WorldMap w) {
        for (Ach a : list) {
            if (a.id.equals(id) && !a.unlocked) {
                a.unlocked = true;
                int gm=Math.max(1,a.rewardGold/200); w.res.gems+=gm; w.res.gold+=a.rewardGold;
                w.lastEventMessage = Lang.t("ДОСТИЖЕНИЕ: ", "ACHIEVEMENT: ") + a.getName() + " (+" + a.rewardGold + Lang.t("з)", "g)");
            }
        }
    }

    public static String getChangelogText() {
        if (Lang.isEn) {
            return """
                === v0.1.0 beta ===
* First Beta Release!
* Added 1-minute Dynamic Trade Exchange.
* Added Community Dedicated Servers (--server) & Server Browser.
* Added smoke & steam particles.

=== v0.0.8 alpha ===
* Base production strictly 4.0/s (+1.0/s per level).
* Added visual service radius (4 + level tiles) for Fire, Rescue, Police & Medical buildings.
* Fire extinguishing time: 4s for 1 Fire Station, 2s for 2, etc.

=== v0.0.7 alpha ===
* Removed taxes. Added Save/Load & Skin Shop (Gems: 10k Gold = 1 Gem, +1 every 3m, +Achievements).

=== v0.0.6 alpha [MAJOR UPDATE] ===
                * Added real-time construction timers for buildings (2s, 5s, 7s for Emergency, 10s for high-tier).
                * Gold income is now paid out every 2 seconds (prevents 5x speed exploit).
                * Added Emigration tracker ("Left: X") when citizens leave due to hunger or fires.
                * Added Achievements system with gold rewards.
                * Added this Update Changelog window.

                === v0.0.5 alpha ===
                * Added instant RU / EN language switcher.

                === v0.0.4 alpha ===
                * Java2D Frustum Culling optimization & native Linux system tray icon.

                === v0.0.3 alpha ===
                * Added Emergency Services tab (Clinic, Hospital, Fire Station, Police, Rescue Service).
                * Added in-game calendar & monthly fire randomizer.

                === v0.0.2 alpha ===
                * Expanded map to 40x40, added Offshore Oil Rigs (water only) & Pumpjacks (land only).

                === v0.0.1 alpha ===
                * Initial 2.5D isometric engine release.
                """;
        }
        return """
            === v0.1.0 beta ===
* First Beta Release!
* Added 1-minute Dynamic Trade Exchange.
* Added Community Dedicated Servers (--server) & Server Browser.
* Added smoke & steam particles.

=== v0.0.8 alpha ===
* Base production strictly 4.0/s (+1.0/s per level).
* Added visual service radius (4 + level tiles) for Fire, Rescue, Police & Medical buildings.
* Fire extinguishing time: 4s for 1 Fire Station, 2s for 2, etc.

=== v0.0.7 alpha ===
* Removed taxes. Added Save/Load & Skin Shop (Gems: 10k Gold = 1 Gem, +1 every 3m, +Achievements).

=== v0.0.6 alpha [БОЛЬШОЕ ОБНОВЛЕНИЕ] ===
            * Добавлено время строительства зданий (2 сек — базовые, 5 сек — фермы и уникальные, 7 сек — вся категория экстренных служб, 10 сек — самые прибыльные и крутые).
            * Выплата золота переведена на цикл раз в 2 секунды (исправлен баланс на скорости 5x).
            * Добавлена эмиграция жителей с точным счётчиком: «Улетели: X» (при голоде, низком счастье или пожарах).
            * Добавлена система достижений с наградами в золоте.
            * Добавлен этот список обновлений (Changelog).

            === v0.0.5 alpha ===
            * Добавлено переключение языка Русский / English (RU / EN).

            === v0.0.4 alpha ===
            * Оптимизация рендера Java2D (Frustum Culling) и иконка в системном трее.

            === v0.0.3 alpha ===
            * Добавлена вкладка «Экстренные службы» (Поликлиника, Госпиталь, Пожарная часть, Полиция, Служба спасения).
            * Добавлен игровой календарь и ежемесячный рандомайзер пожаров.

            === v0.0.2 alpha ===
            * Карта расширена до 40x40, добавлены морские Нефтевышки (только на воде) и Нефтекачалки (на земле).

            === v0.0.1 alpha ===
            * Первый запуск 2.5D изометрического движка.
            """;
    }
}
