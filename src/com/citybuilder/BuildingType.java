package com.citybuilder;
import java.awt.Color;
public enum BuildingType {
    TOWN_HALL("Мэрия", "Town Hall", "Центр управления (макс. 1 шт.).", "Control center (max 1).", 10, 0, 0, 0, 0, 0, new Color(218, 165, 32), "ОСНОВНЫЕ", "CORE", false),
    HUT("Жилой дом", "House", "Увеличивает население и налоги (Стройка: 2с).", "Increases population & taxes (Build: 2s).", 10, 40, 20, 0, 0, 2, new Color(205, 133, 63), "ЖИЛЬЕ", "HOUSING", false),
    TAVERN("Таверна", "Tavern", "Повышает счастье и доход (Стройка: 5с).", "Boosts happiness & income (Build: 5s).", 5, 90, 60, 20, 0, 5, new Color(180, 90, 50), "ЖИЛЬЕ", "HOUSING", false),

    CLINIC("Поликлиника", "Clinic", "Базовая медпомощь (Стройка: 7с).", "Basic healthcare (Build: 7s).", 5, 80, 45, 40, 0, 7, new Color(220, 240, 245), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    HOSPITAL("Госпиталь", "Hospital", "Крупный медцентр (Стройка: 7с).", "Major medical center (Build: 7s).", 5, 160, 80, 110, 0, 7, new Color(240, 248, 255), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    FIRE_STATION("Пожарная часть", "Fire Station", "Тушит пожары в городе (Стройка: 7с).", "Extinguishes city fires (Build: 7s).", 5, 110, 60, 70, 0, 7, new Color(210, 45, 45), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    POLICE_STATION("Полицейский участок", "Police Station", "Снижает преступность (Стройка: 7с).", "Reduces crime (Build: 7s).", 5, 120, 50, 80, 0, 7, new Color(45, 85, 165), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    RESCUE_SERVICE("Служба спасения", "Rescue Service", "МЧС: спасает от ЧС (Стройка: 7с).", "Emergency rescue (Build: 7s).", 5, 150, 70, 90, 0, 7, new Color(235, 120, 25), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),

    SAWMILL("Лесопилка", "Sawmill", "Добывает древесину (Стройка: 2с).", "Produces wood (Build: 2s).", 7, 50, 10, 10, 0, 2, new Color(139, 90, 43), "ДОБЫЧА", "RESOURCES", false),
    MINE("Шахта", "Stone Mine", "Добывает камень (Стройка: 2с).", "Produces stone (Build: 2s).", 7, 80, 50, 10, 0, 2, new Color(110, 115, 125), "ДОБЫЧА", "RESOURCES", false),
    FARM("Ферма", "Farm", "Производит еду (Стройка: 5с).", "Produces food (Build: 5s).", 7, 45, 30, 5, 0, 5, new Color(218, 185, 70), "ДОБЫЧА", "RESOURCES", false),
    WINDMILL("Ветряк", "Windmill", "Удваивает еду (Стройка: 5с).", "Boosts food (Build: 5s).", 5, 110, 70, 40, 0, 5, new Color(225, 215, 195), "ДОБЫЧА", "RESOURCES", false),
    OIL_PUMP("Нефтекачалка", "Oil Pumpjack", "ТОЛЬКО на земле. Добывает нефть (Стройка: 10с).", "Land ONLY. Produces oil (Build: 10s).", 7, 200, 110, 90, 0, 10, new Color(65, 70, 80), "ДОБЫЧА", "RESOURCES", false),
    OIL_RIG("Нефтевышка", "Offshore Oil Rig", "ТОЛЬКО на воде! Добывает нефть (Стройка: 10с).", "Water ONLY! Produces oil (Build: 10s).", 7, 450, 220, 200, 0, 10, new Color(220, 110, 30), "ДОБЫЧА", "RESOURCES", true),
    GOLD_MINE("Золотой рудник", "Gold Mine", "Добывает золото (Стройка: 10с).", "Mines gold (Build: 10s).", 7, 160, 90, 80, 0, 10, new Color(255, 200, 40), "ДОБЫЧА", "RESOURCES", false),

    WAREHOUSE("Склад", "Warehouse", "Лимит хранения +600 (Стройка: 2с).", "Storage +600 (Build: 2s).", 5, 70, 60, 30, 0, 2, new Color(160, 120, 80), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    MARKET("Рынок", "Market", "Увеличивает налоги (Стройка: 10с).", "Increases taxes (Build: 10s).", 5, 100, 80, 40, 0, 10, new Color(220, 110, 60), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    FACTORY("Завод", "Factory", "Перерабатывает нефть в золото (Стройка: 10с).", "Refines oil into gold (Build: 10s).", 5, 300, 150, 180, 30, 10, new Color(140, 75, 65), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    POWER_PLANT("Электростанция", "Power Plant", "+12% ко всей добыче (Стройка: 10с).", "+12% all production (Build: 10s).", 5, 280, 140, 160, 50, 10, new Color(70, 130, 180), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),

    WATCHTOWER("Сторожевая башня", "Watchtower", "Защита границ (Стройка: 2с).", "Border defense (Build: 2s).", 2, 60, 20, 50, 0, 2, new Color(130, 130, 135), "АРМИЯ", "MILITARY", false),
    BARRACKS("Казармы", "Barracks", "Военная мощь (Стройка: 10с).", "Military power (Build: 10s).", 5, 120, 80, 60, 0, 10, new Color(150, 50, 50), "АРМИЯ", "MILITARY", false),
    ARCHERY("Стрельбище", "Archery Range", "Лучники (Стройка: 10с).", "Archers (Build: 10s).", 5, 140, 100, 50, 0, 10, new Color(65, 115, 65), "АРМИЯ", "MILITARY", false),
    BLACKSMITH("Кузница", "Blacksmith", "Броня и оружие (Стройка: 10с).", "Armor & weapons (Build: 10s).", 5, 130, 60, 90, 0, 10, new Color(80, 80, 90), "АРМИЯ", "MILITARY", false),

    PARK("Городской парк", "City Park", "Повышает счастье (Стройка: 2с).", "Boosts happiness (Build: 2s).", 2, 50, 30, 10, 0, 2, new Color(60, 175, 75), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    ACADEMY("Академия", "Academy", "Очки науки (Стройка: 10с).", "Science points (Build: 10s).", 5, 180, 100, 120, 0, 10, new Color(75, 105, 175), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    FOUNDER_STATUE("Статуя Основателя", "Founder Statue", "Чудо (1 шт.): +25% к добыче (Стройка: 5с).", "Wonder (max 1): +25% production (Build: 5s).", 1, 500, 200, 300, 0, 5, new Color(240, 215, 110), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    GRAND_LIBRARY("Великая Библиотека", "Grand Library", "Чудо (1 шт.): +50% к науке (Стройка: 5с).", "Wonder (max 1): +50% science (Build: 5s).", 1, 600, 250, 250, 0, 5, new Color(135, 95, 185), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false);

    public final String titleRu, titleEn, descRu, descEn, catRu, catEn;
    public final int maxLevel, costGold, costWood, costStone, costOil, buildTime;
    public final Color baseColor;
    public final boolean waterOnly;

    BuildingType(String titleRu, String titleEn, String descRu, String descEn, int maxLevel, int costGold, int costWood, int costStone, int costOil, int buildTime, Color baseColor, String catRu, String catEn, boolean waterOnly) {
        this.titleRu = titleRu; this.titleEn = titleEn; this.descRu = descRu; this.descEn = descEn;
        this.maxLevel = maxLevel; this.costGold = costGold; this.costWood = costWood; this.costStone = costStone; this.costOil = costOil;
        this.buildTime = buildTime; this.baseColor = baseColor; this.catRu = catRu; this.catEn = catEn; this.waterOnly = waterOnly;
    }
    public String getTitle() { return Lang.isEn ? titleEn : titleRu; }
    public String getDesc() { return Lang.isEn ? descEn : descRu; }
    public String getCat() { return Lang.isEn ? catEn : catRu; }
}
