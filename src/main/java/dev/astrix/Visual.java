package dev.astrix;

import java.util.List;

record Visual(String name, String category, String description) {
    static final List<Visual> ALL = List.of(
        new Visual("Top HUD", "HUD", "Верхняя панель с названием мода"),
        new Visual("FPS", "HUD", "Частота кадров на верхней панели"),
        new Visual("Ping", "HUD", "Задержка соединения на верхней панели"),
        new Visual("CPS", "PvP", "Клики левой кнопкой за секунду"),
        new Visual("XYZ", "HUD", "Координаты игрока на верхней панели"),
        new Visual("Biome", "HUD", "Текущий биом на верхней панели"),
        new Visual("Keystrokes", "PvP", "Нажатия WASD и пробела на экране"),
        new Visual("Target HUD", "PvP", "HP и броня игрока в прицеле"),
        new Visual("Target Ring", "Player", "Кольцо вокруг игрока в прицеле"),
        new Visual("Hit Particles", "Hit Effects", "Цветные частицы при ударе"),
        new Visual("Crosshair", "PvP", "Цветной крестик в центре экрана"),
        new Visual("Armor Status", "PvP", "Надетая броня и её прочность"),
        new Visual("Potion Status", "PvP", "Эффекты, уровень и оставшееся время"),
        new Visual("Session Timer", "HUD", "Время с запуска игры"));
}
