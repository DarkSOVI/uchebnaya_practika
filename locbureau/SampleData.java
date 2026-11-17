package locbureau;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Тестовые данные: фрагмент ресурсов вымышленной игры Aether Quest. */
public final class SampleData {
    public static final String RESOURCE = """

            # Фрагмент строковых ресурсов игры Aether Quest
            MENU_START=Start game
            MENU_EXIT=Exit
            HUD_HEALTH=Health: {0}/{1}
            HUD_MANA=Mana cost: {0}
            QUEST_NEW=New quest: <b>{name}</b> added to the journal
            ITEM_POTION=Healing Potion restores %d points of health
            ITEM_POTION_BIG=Healing Potion restores %d points of health
            DLG_01=Welcome, traveler!\\nThe Crystal Tower awaits you.
            DLG_02=The Crystal Tower is guarded by ancient spirits.
            SPELL_FIRE=Fireball deals {0} damage to all enemies in range
            BAD LINE WITHOUT SEPARATOR
            MENU_START=Duplicate key
            """;

    private SampleData() {
    }

    public static TranslationMemory memory() {
        TranslationMemory tm = new TranslationMemory(new LevenshteinSimilarity(), 0.75);
        String m = Placeholders.MASK;
        tm.add("Start game", "Начать игру");
        tm.add("Exit", "Выход");
        tm.add("Health: " + m + "/" + m, "Здоровье: {0}/{1}");
        tm.add("Welcome, traveler!" + m + "The Ancient Tower awaits you.",
                "Добро пожаловать, путник!\\nДревняя башня ждёт тебя.");
        return tm;
    }

    public static List<Translator> translators() {
        return List.of(
                new Translator("Иванова А.", Set.of("ru"), 6.0),
                new Translator("Петров Б.", Set.of("ru", "de"), 5.0),
                new Translator("Schmidt K.", Set.of("de"), 7.0));
    }

    public static Map<String, String> glossary() {
        Map<String, String> glossary = new LinkedHashMap<>();
        glossary.put("Crystal Tower", "Хрустальная башня");
        glossary.put("Mana", "мана");
        return glossary;
    }

    public static Map<String, String> translationsRu() {
        return Map.of(
                "MENU_START", "Начать игру",
                "MENU_EXIT", "Выход",
                "HUD_HEALTH", "Здоровье: {0}",                       // потерян плейсхолдер
                "HUD_MANA", "Затраты маны: {0}",
                "QUEST_NEW", "Новое задание: <b>{name}</b> добавлено в журнал",
                "ITEM_POTION", "Зелье лечения восстанавливает %d здоровья",
                "ITEM_POTION_BIG", "",                                 // нет перевода
                "DLG_01", "Добро пожаловать, путник!\\nБашня из хрусталя ждёт тебя.", // термин
                "DLG_02", "Хрустальная башня охраняется древними духами.",
                "SPELL_FIRE", "<i>Огненный шар наносит {0} урона всем врагам в радиусе действия");
    }
}
