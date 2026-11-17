package locbureau;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Служебные элементы строк: плейсхолдеры, теги, подсчёт слов. */
public final class Placeholders {
    /** Символ-заменитель плейсхолдера. */
    public static final String MASK = "\u27e6\u27e7";
    /** {0}, {name}, %s, %d, %1$s, теги разметки и литерал \n. */
    public static final Pattern PLACEHOLDER = Pattern.compile(
            "\\{[A-Za-z0-9_]+\\}|%(?:\\d+\\$)?[sdf]|</?[A-Za-z][^<>]*>|\\\\n");
    public static final Pattern TAG = Pattern.compile("</?[A-Za-z][^<>]*>");
    private static final Pattern WORD =
            Pattern.compile("[^\\W_]+", Pattern.UNICODE_CHARACTER_CLASS);

    private Placeholders() {
    }

    public static List<String> find(String text) {
        return PLACEHOLDER.matcher(text).results().map(MatchResult::group).toList();
    }

    public static String mask(String text) {
        return PLACEHOLDER.matcher(text).replaceAll(Matcher.quoteReplacement(MASK));
    }

    /** Число слов в строке без учёта плейсхолдеров. O(L). */
    public static int countWords(String masked) {
        return (int) WORD.matcher(masked).results().count();
    }

    /** Мультимножество: элемент -> число вхождений. */
    public static Map<String, Integer> multiset(List<String> items) {
        Map<String, Integer> result = new HashMap<>();
        for (String item : items) {
            result.merge(item, 1, Integer::sum);
        }
        return result;
    }
}
