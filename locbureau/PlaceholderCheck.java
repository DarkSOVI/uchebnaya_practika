package locbureau;

import java.util.List;
import java.util.stream.Collectors;

/** Набор плейсхолдеров и тегов перевода должен совпадать с исходным. O(L). */
public class PlaceholderCheck extends BaseCheck {

    public PlaceholderCheck() {
        super("PLACEHOLDER");
    }

    @Override
    public List<Defect> check(Segment segment, String target) {
        var actual = Placeholders.multiset(Placeholders.find(target));
        var expected = Placeholders.multiset(segment.placeholders());
        if (actual.equals(expected)) {
            return List.of();
        }
        String shown = segment.placeholders().stream().map(p -> "'" + p + "'")
                .collect(Collectors.joining(", ", "[", "]"));
        return List.of(defect(segment, "набор плейсхолдеров отличается от " + shown));
    }
}
