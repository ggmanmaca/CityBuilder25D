package com.citybuilder;
import java.awt.Color;
public enum BuildingType {
    TOWN_HALL("Мэрия", "Центр управления (макс. 1 шт.). Определяет макс. уровень зданий.", 10, 0, 0, 0, 0, new Color(218, 165, 32), "ОСНОВНЫЕ", false),
    HUT("Жилой дом", "Увеличивает население и приносит налоги.", 10, 40, 20, 0, 0, new Color(205, 133, 63), "ЖИЛЬЕ", false),
    TAVERN("Таверна", "Повышает счастье и доход.", 5, 90, 60, 20, 0, new Color(180, 90, 50), "ЖИЛЬЕ", false),

    CLINIC("Поликлиника", "Базовая медпомощь, повышает здоровье и счастье.", 5, 80, 45, 40, 0, new Color(220, 240, 245), "ЭКСТРЕННЫЕ СЛУЖБЫ", false),
    HOSPITAL("Госпиталь", "Крупный медцентр. Сильно ускоряет рост населения и счастье.", 5, 160, 80, 110, 0, new Color(240, 248, 255), "ЭКСТРЕННЫЕ СЛУЖБЫ", false),
    FIRE_STATION("Пожарная часть", "Автоматически тушит пожары в городе.", 5, 110, 60, 70, 0, new Color(210, 45, 45), "ЭКСТРЕННЫЕ СЛУЖБЫ", false),
    POLICE_STATION("Полицейский участок", "Снижает преступность, повышает счастье и сбор налогов.", 5, 120, 50, 80, 0, new Color(45, 85, 165), "ЭКСТРЕННЫЕ СЛУЖБЫ", false),
    RESCUE_SERVICE("Служба спасения", "МЧС: спасает здания от разрушения при пожаре и ЧС.", 5, 150, 70, 90, 0, new Color(235, 120, 25), "ЭКСТРЕННЫЕ СЛУЖБЫ", false),

    SAWMILL("Лесопилка", "Добывает древесину.", 7, 50, 10, 10, 0, new Color(139, 90, 43), "ДОБЫЧА", false),
    MINE("Шахта", "Добывает камень и руду.", 7, 80, 50, 10, 0, new Color(110, 115, 125), "ДОБЫЧА", false),
    OIL_PUMP("Нефтекачалка", "Строится ТОЛЬКО на земле. Дает +2.8 нефти/с и +3 з./с.", 7, 200, 110, 90, 0, new Color(65, 70, 80), "ДОБЫЧА", false),
    OIL_RIG("Нефтевышка", "Строится ТОЛЬКО на воде! Дает +6.5 нефти/с и +12 з./с.", 7, 450, 220, 200, 0, new Color(220, 110, 30), "ДОБЫЧА", true),
    FARM("Ферма", "Производит еду.", 7, 45, 30, 5, 0, new Color(218, 185, 70), "ДОБЫЧА", false),
    WINDMILL("Ветряк", "Удваивает производство еды.", 5, 110, 70, 40, 0, new Color(225, 215, 195), "ДОБЫЧА", false),
    GOLD_MINE("Золотой рудник", "Добывает золото.", 7, 160, 90, 80, 0, new Color(255, 200, 40), "ДОБЫЧА", false),

    FACTORY("Завод", "Перерабатывает нефть в золото.", 5, 300, 150, 180, 30, new Color(140, 75, 65), "ПРОМЫШЛЕННОСТЬ", false),
    POWER_PLANT("Электростанция", "Ускоряет добычу всех ресурсов на +12%.", 5, 280, 140, 160, 50, new Color(70, 130, 180), "ПРОМЫШЛЕННОСТЬ", false),
    WAREHOUSE("Склад", "Увеличивает лимит хранения на +600.", 5, 70, 60, 30, 0, new Color(160, 120, 80), "ПРОМЫШЛЕННОСТЬ", false),
    MARKET("Рынок", "Увеличивает налоговые сборы.", 5, 100, 80, 40, 0, new Color(220, 110, 60), "ПРОМЫШЛЕННОСТЬ", false),

    BARRACKS("Казармы", "Увеличивают военную мощь.", 5, 120, 80, 60, 0, new Color(150, 50, 50), "АРМИЯ", false),
    ARCHERY("Стрельбище", "Готовит лучников.", 5, 140, 100, 50, 0, new Color(65, 115, 65), "АРМИЯ", false),
    BLACKSMITH("Кузница", "Усиливает броню и оружие.", 5, 130, 60, 90, 0, new Color(80, 80, 90), "АРМИЯ", false),
    WATCHTOWER("Сторожевая башня", "Защищает границы города.", 2, 60, 20, 50, 0, new Color(130, 130, 135), "АРМИЯ", false),

    ACADEMY("Академия", "Генерирует очки науки.", 5, 180, 100, 120, 0, new Color(75, 105, 175), "НАУКА И ДЕКОР", false),
    PARK("Городской парк", "Повышает счастье жителей.", 2, 50, 30, 10, 0, new Color(60, 175, 75), "НАУКА И ДЕКОР", false),
    FOUNDER_STATUE("Статуя Основателя", "Чудо: +25% ко всей добыче.", 1, 500, 200, 300, 0, new Color(240, 215, 110), "НАУКА И ДЕКОР", false),
    GRAND_LIBRARY("Великая Библиотека", "Чудо: +50% к науке.", 1, 600, 250, 250, 0, new Color(135, 95, 185), "НАУКА И ДЕКОР", false);

    public final String title, description, category;
    public final int maxLevel, costGold, costWood, costStone, costOil;
    public final Color baseColor;
    public final boolean waterOnly;
    BuildingType(String title, String description, int maxLevel, int costGold, int costWood, int costStone, int costOil, Color baseColor, String category, boolean waterOnly) {
        this.title = title; this.description = description; this.maxLevel = maxLevel;
        this.costGold = costGold; this.costWood = costWood; this.costStone = costStone; this.costOil = costOil;
        this.baseColor = baseColor; this.category = category; this.waterOnly = waterOnly;
    }
}
