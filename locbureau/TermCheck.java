package locbureau;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Соблюдение терминологии глоссария. O(g*L). */
public class TermCheck extends BaseCheck {
    private final List<Term> terms = new ArrayList<>();

    public TermCheck(Map<String, String> glossary) {
        super("TERM");
        for (Map.Entry<String, String> e : glossary.entrySet()) {
            Pattern pattern = Pattern.compile("\\b" + Pattern.quote(e.getKey()) + "\\b",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            terms.add(new Term(pattern, e.getKey(), e.getValue()));
        }
    }

    @Override
    public List<Defect> check(Segment segment, String target) {
        List<Defect> defects = new ArrayList<>();
        String lowered = target.toLowerCase();
        for (Term term : terms) {
            if (term.pattern().matcher(segment.text()).find()) {
                String wanted = term.target().toLowerCase();
                // основа термина: грубый учёт падежных окончаний
                String stem = wanted.substring(0, Math.min(wanted.length(),
                        Math.max(3, wanted.length() - 2)));
                if (!lowered.contains(stem)) {
                    defects.add(defect(segment, "термин «" + term.source()
                            + "» должен переводиться как «" + term.target() + "»"));
                }
            }
        }
        return defects;
    }

    private record Term(Pattern pattern, String source, String target) {
    }
}
