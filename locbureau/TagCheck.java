package locbureau;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;

/** Проверка вложенности парных тегов стеком. O(L). */
public class TagCheck extends BaseCheck {

    public TagCheck() {
        super("TAGS");
    }

    @Override
    public List<Defect> check(Segment segment, String target) {
        return balanced(target) ? List.of()
                : List.of(defect(segment, "нарушена вложенность тегов"));
    }

    public static boolean balanced(String text) {
        Deque<String> stack = new ArrayDeque<>();
        Matcher matcher = Placeholders.TAG.matcher(text);
        while (matcher.find()) {
            String tag = matcher.group();
            if (tag.endsWith("/>")) {
                continue;
            }
            String name = tag.replaceFirst("^[</]+", "").split("[\\s=/>]", 2)[0];
            if (tag.startsWith("</")) {
                if (stack.isEmpty() || !stack.pop().equals(name)) {
                    return false;
                }
            } else {
                stack.push(name);
            }
        }
        return stack.isEmpty();
    }
}
