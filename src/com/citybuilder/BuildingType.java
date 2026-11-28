package com.citybuilder;
import java.awt.Color;
public enum BuildingType {
    TOWN_HALL("Мэрия", "Town Hall", "Центр управления (макс. 1 шт.). Определяет макс. уровень зданий.", "Control center (max 1). Sets max building level.", 10, 0, 0, 0, 0, new Color(218, 165, 32), "ОСНОВНЫЕ", "CORE", false),
    HUT("Жилой дом", "House", "Увеличивает население и приносит налоги.", "Increases population and tax income.", 10, 40, 20, 0, 0, new Color(205, 133, 63), "ЖИЛЬЕ", "HOUSING", false),
    TAVERN("Таверна", "Tavern", "Повышает счастье и доход.", "Boosts happiness and income.", 5, 90, 60, 20, 0, new Color(180, 90, 50), "ЖИЛЬЕ", "HOUSING", false),

    CLINIC("Поликлиника", "Clinic", "Базовая медпомощь, повышает здоровье и счастье.", "Basic healthcare, improves health and happiness.", 5, 80, 45, 40, 0, new Color(220, 240, 245), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    HOSPITAL("Госпиталь", "Hospital", "Крупный медцентр. Сильно ускоряет рост населения и счастье.", "Major medical center. Boosts population growth.", 5, 160, 80, 110, 0, new Color(240, 248, 255), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    FIRE_STATION("Пожарная часть", "Fire Station", "Автоматически тушит пожары в городе.", "Automatically extinguishes fires in the city.", 5, 110, 60, 70, 0, new Color(210, 45, 45), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    POLICE_STATION("Полицейский участок", "Police Station", "Снижает преступность, повышает счастье и сбор налогов.", "Reduces crime, boosts happiness and taxes.", 5, 120, 50, 80, 0, new Color(45, 85, 165), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),
    RESCUE_SERVICE("Служба спасения", "Rescue Service", "МЧС: спасает здания от разрушения при пожаре и ЧС.", "Emergency rescue: saves buildings from fire damage.", 5, 150, 70, 90, 0, new Color(235, 120, 25), "ЭКСТРЕННЫЕ СЛУЖБЫ", "EMERGENCY", false),

    SAWMILL("Лесопилка", "Sawmill", "Добывает древесину.", "Produces wood.", 7, 50, 10, 10, 0, new Color(139, 90, 43), "ДОБЫЧА", "RESOURCES", false),
    MINE("Шахта", "Stone Mine", "Добывает камень и руду.", "Produces stone and ore.", 7, 80, 50, 10, 0, new Color(110, 115, 125), "ДОБЫЧА", "RESOURCES", false),
    OIL_PUMP("Нефтекачалка", "Oil Pumpjack", "Строится ТОЛЬКО на земле. Дает +2.8 нефти/с и +3 з./с.", "Land ONLY. Produces +2.8 oil/s and +3 gold/s.", 7, 200, 110, 90, 0, new Color(65, 70, 80), "ДОБЫЧА", "RESOURCES", false),
    OIL_RIG("Нефтевышка", "Offshore Oil Rig", "Строится ТОЛЬКО на воде! Дает +6.5 нефти/с и +12 з./с.", "Water ONLY! Produces +6.5 oil/s and +12 gold/s.", 7, 450, 220, 200, 0, new Color(220, 110, 30), "ДОБЫЧА", "RESOURCES", true),
    FARM("Ферма", "Farm", "Производит еду.", "Produces food.", 7, 45, 30, 5, 0, new Color(218, 185, 70), "ДОБЫЧА", "RESOURCES", false),
    WINDMILL("Ветряк", "Windmill", "Удваивает производство еды.", "Boosts food production.", 5, 110, 70, 40, 0, new Color(225, 215, 195), "ДОБЫЧА", "RESOURCES", false),
    GOLD_MINE("Золотой рудник", "Gold Mine", "Добывает золото.", "Mines gold.", 7, 160, 90, 80, 0, new Color(255, 200, 40), "ДОБЫЧА", "RESOURCES", false),

    FACTORY("Завод", "Factory", "Перерабатывает нефть в золото.", "Refines oil into gold.", 5, 300, 150, 180, 30, new Color(140, 75, 65), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    POWER_PLANT("Электростанция", "Power Plant", "Ускоряет добычу всех ресурсов на +12%.", "Boosts all resource production by +12%.", 5, 280, 140, 160, 50, new Color(70, 130, 180), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    WAREHOUSE("Склад", "Warehouse", "Увеличивает лимит хранения на +600.", "Increases storage capacity by +600.", 5, 70, 60, 30, 0, new Color(160, 120, 80), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),
    MARKET("Рынок", "Market", "Увеличивает налоговые сборы.", "Increases tax collection.", 5, 100, 80, 40, 0, new Color(220, 110, 60), "ПРОМЫШЛЕННОСТЬ", "INDUSTRY", false),

    BARRACKS("Казармы", "Barracks", "Увеличивают военную мощь.", "Increases military power.", 5, 120, 80, 60, 0, new Color(150, 50, 50), "АРМИЯ", "MILITARY", false),
    ARCHERY("Стрельбище", "Archery Range", "Готовит лучников.", "Trains archers.", 5, 140, 100, 50, 0, new Color(65, 115, 65), "АРМИЯ", "MILITARY", false),
    BLACKSMITH("Кузница", "Blacksmith", "Усиливает броню и оружие.", "Upgrades armor and weapons.", 5, 130, 60, 90, 0, new Color(80, 80, 90), "АРМИЯ", "MILITARY", false),
    WATCHTOWER("Сторожевая башня", "Watchtower", "Защищает границы города.", "Defends city borders.", 2, 60, 20, 50, 0, new Color(130, 130, 135), "АРМИЯ", "MILITARY", false),

    ACADEMY("Академия", "Academy", "Генерирует очки науки.", "Generates science points.", 5, 180, 100, 120, 0, new Color(75, 105, 175), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    PARK("Городской парк", "City Park", "Повышает счастье жителей.", "Increases citizen happiness.", 2, 50, 30, 10, 0, new Color(60, 175, 75), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    FOUNDER_STATUE("Статуя Основателя", "Founder Statue", "Чудо: +25% ко всей добыче.", "Wonder: +25% to all production.", 1, 500, 200, 300, 0, new Color(240, 215, 110), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false),
    GRAND_LIBRARY("Великая Библиотека", "Grand Library", "Чудо: +50% к науке.", "Wonder: +50% to science.", 1, 600, 250, 250, 0, new Color(135, 95, 185), "НАУКА И ДЕКОР", "SCIENCE & DECOR", false);

    public final String titleRu, titleEn, descRu, descEn, catRu, catEn;
    public final int maxLevel, costGold, costWood, costStone, costOil;
    public final Color baseColor;
    public final boolean waterOnly;

    BuildingType(String titleRu, String titleEn, String descRu, String descEn, int maxLevel, int costGold, int costWood, int costStone, int costOil, Color baseColor, String catRu, String catEn, boolean waterOnly) {
        this.titleRu = titleRu; this.titleEn = titleEn; this.descRu = descRu; this.descEn = descEn;
        this.maxLevel = maxLevel; this.costGold = costGold; this.costWood = costWood; this.costStone = costStone; this.costOil = costOil;
        this.baseColor = baseColor; this.catRu = catRu; this.catEn = catEn; this.waterOnly = waterOnly;
    }
    public String getTitle() { return Lang.isEn ? titleEn : titleRu; }
    public String getDesc() { return Lang.isEn ? descEn : descRu; }
    public String getCat() { return Lang.isEn ? catEn : catRu; }
}
