package dev.bedvisuals.core;

import dev.bedvisuals.modules.visuals.ClickGuiModule;
import java.util.HashMap;
import java.util.Map;

public final class Lang {
    private static final Map<String, String> RU = new HashMap<String, String>(512);

    private Lang() {
    }

    private static void put(String en, String ru) {
        RU.put(en, ru);
    }

    public static boolean isRussian() {
        return ClickGuiModule.isRussian();
    }

    public static String tr(String key) {
        if (key == null) {
            return "";
        }
        if (isRussian()) {
            String found = RU.get(key);
            if (found != null) {
                return found;
            }
        }
        return key;
    }

    public static String moduleName(Module mod) {
        return mod == null ? "" : tr(mod.getName());
    }

    public static String moduleDesc(Module mod) {
        return mod == null ? "" : tr(mod.getDescription());
    }

    public static String settingName(Setting<?> s) {
        return s == null ? "" : tr(s.getName());
    }

    public static String mode(String val) {
        return tr(val);
    }

    static {
        // Categories & tabs
        put("Visuals", "Визуалы");
        put("Cosmetics", "Косметика");
        put("HUD", "HUD");
        put("World", "Мир");
        put("Configs", "Конфиги");

        // GUI chrome
        put("Search...", "Поиск...");
        put("Preview", "Предпросмотр");
        put("Theme Accent", "Акцент темы");
        put("Open HUD Editor", "Редактор HUD");
        put("Reset", "Сброс");
        put("None", "Нет");
        put("Bind: ", "Бинд: ");
        put("Bind: Press key...", "Бинд: Нажми клавишу...");
        put("Enabled", "Включено");
        put("Disabled", "Выключено");
        put("ON", "ВКЛ");
        put("OFF", "ВЫКЛ");
        put("Sync: ON", "Тема: ВКЛ");
        put("Sync", "Тема");
        put("No matching modules", "Модули не найдены");
        put("No modules in category", "Нет модулей в категории");
        put("Active", "Активно");
        put("Profile: ", "Профиль: ");
        put("UI: Liquid", "Меню: Стекло");
        put("UI: Grid", "Меню: Сетка");
        put("Legit 1.8.9", "Легит 1.8.9");
        put("Config Profiles", "Профили конфигов");
        put("Active: ", "Активный: ");
        put("New Config Name", "Имя нового конфига");
        put("Enter profile name...", "Введите имя профиля...");
        put("Save New", "Сохранить новый");
        put("Quick-Save", "Быстро сохр.");
        put("Copy Code", "Код (буфер)");
        put("Import Code", "Импорт кода");
        put("Reset All", "Сбросить всё");
        put("Saved Configs", "Сохранённые конфиги");
        put("Load", "Загр.");
        put("Save", "Сохр.");
        put("Del", "Удал.");
        put("Bind Server", "К серверу");
        put("Snap: ON", "Сетка: ВКЛ");
        put("Snap: OFF", "Сетка: ВЫКЛ");
        put("Undo", "Назад");
        put("Center", "Центр");
        put("Done", "Готово");
        put("ClickGUI", "Меню модов");
        put("Singleplayer", "Одиночная игра");
        put("Multiplayer", "Сетевая игра");
        put("Options", "Настройки");
        put("Quit", "Выход");
        put("Quick Play", "Быстрый вход");

        // Theme animation modes
        put("Static", "Статика");
        put("Wave", "Волна");
        put("Breathing", "Дыхание");
        put("Rainbow", "Радуга");

        // HUD styles
        put("Glass", "Стекло");
        put("Glossy", "Глянец");
        put("Hard", "Строгий");
        put("Maximalism", "Максимализм");
        put("Liquid Bed", "Liquid Bed");
        put("Sidebar Grid", "Сетка");

        // Visuals modules
        put("Click GUI", "Меню и стиль");
        put("1.7 Animations", "1.7 Анимации");
        put("Custom Hand", "Позиция рук");
        put("Hit Color", "Цвет удара");
        put("Hurt Cam", "Тряска урона");
        put("Block Overlay", "Обводка блока");
        put("Hitbox Customizer", "Хитбоксы F3+B");
        put("Full Bright", "Яркость");
        put("Low Fire", "Низкий огонь");
        put("Name Tags", "Никнеймы");
        put("Motion Blur", "Размытие в движении");
        put("Aspect Ratio", "Растяг экрана");
        put("Kill Effects", "Эффекты киллов");

        // Cosmetics modules
        put("Cape", "Плащ");
        put("Halo", "Нимб");
        put("China Hat", "Китайская шляпа");
        put("Jump Circles", "Круги прыжка");
        put("Hit Particles", "Частицы ударов");
        put("Trails", "След (Трейл)");
        put("Item Physic", "Физика предметов");

        // HUD modules
        put("Watermark", "Ватермарка");
        put("Keystrokes", "Клавиши");
        put("CPS Counter", "Счётчик CPS");
        put("FPS & Ping HUD", "FPS и Пинг");
        put("Toggle Sprint", "Авто-спринт");
        put("Target HUD", "Таргет HUD");
        put("BedWars Resources", "Ресурсы BedWars");
        put("BedWars Session", "Сессия BedWars");
        put("Armor HUD", "Броня HUD");
        put("Potion HUD", "Зелья HUD");
        put("Crosshair", "Прицел");
        put("Combo & Reach", "Комбо и Дистанция");
        put("Coords & Direction", "Координаты");
        put("Scoreboard", "Скорборд");
        put("Notifications", "Уведомления");
        put("Hit Sound", "Звуки ударов");

        // World modules
        put("Zoom", "Зум камеры");
        put("Custom Time", "Время суток");
        put("Custom Sky", "Небо");
        put("Custom Fog", "Туман");
        put("Camera Tweaks", "Камера и FOV");
        put("No Render", "Убрать лишнее");
        put("Chat Tweaks", "Чат и AutoGG");
        put("Optimizer", "Оптимизация FPS");

        // Common settings
        put("Scale", "Масштаб");
        put("Language", "Язык");
        put("GUI Style", "Стиль меню");
        put("Smooth Mode", "Плавный рендер");
        put("Font Family", "Шрифт");
        put("Font Size", "Размер шрифта");
        put("GUI Scale", "Масштаб меню");
        put("Corner Radius", "Скругление");
        put("Glass Opacity", "Прозрачность");
        put("HUD Theme", "Тема HUD");
        put("Custom Main Menu", "Своё главное меню");
        put("Color", "Цвет");
        put("Opacity", "Прозрачность");
        put("Intensity", "Интенсивность");
        put("Strength", "Сила");
        put("Size", "Размер");
        put("Speed", "Скорость");
        put("Style", "Стиль");
        put("Volume", "Громкость");
        put("Pitch", "Тон");
        put("Show CPS", "Показывать CPS");
        put("Show Space", "Показывать пробел");
        put("Show Mouse", "Кнопки мыши");
        put("Show HUD", "Показывать HUD");
        put("Blockhit 1.7", "Блокхит 1.7");
        put("Bow & Rod 1.7", "Лук и удочка 1.7");
        put("Eat & Drink 1.7", "Еда и зелья 1.7");
        put("Smooth Sneak", "Плавный присед");
        put("1.7 Armor Flash", "Вспышка брони 1.7");
        put("Shake Strength", "Сила тряски");
        put("Fill Block", "Заливка блока");
        put("Outline Width", "Толщина обводки");
        put("Fire Height", "Высота огня");
        put("Show Own Tag", "Свой ник в F5");
        put("Clean Background", "Чистый фон");
        put("Static FOV", "Статичный FOV");
        put("No Speed FOV", "Без FOV скорости");
        put("3rd Person Dist", "Дистанция 3-го лица");
        put("AutoGG", "Авто-GG");
        put("AutoGG Delay", "Задержка AutoGG");
        put("GG Message", "Текст AutoGG");
        put("Compact Chat", "Схлопывать дубли");
        put("Timestamps", "Время в чате");
        put("Transparent BG", "Прозрачный фон");
        put("Hide Red Numbers", "Скрыть красные цифры");
        put("Reset Session", "Сбросить сессию");
        put("Run Memory GC", "Очистить память");
        put("Unfocused FPS Cap", "FPS в фоне");
        put("Max Particles", "Лимит частиц");
        put("Beds this session", "Кроватей за сессию");
        put("Finals", "Финальных киллов");
        put("Kills", "Киллы");
        put("Beds", "Кровати");
        put("Wins", "Победы");
        put("Streak", "Серия");
    }
}
