package locbureau;

import java.util.List;

/** Длина перевода не должна превышать лимит строки. O(1). */
public class LengthCheck extends BaseCheck {
    private final double expansion;

    /** expansion - коэффициент расширения текста (для пары «английский - русский» 1,5). */
    public LengthCheck(double expansion) {
        super("LENGTH");
        this.expansion = expansion;
    }

    @Override
    public List<Defect> check(Segment segment, String target) {
        int limit = segment.lengthLimit(expansion);
        if (target.length() <= limit) {
            return List.of();
        }
        return List.of(defect(segment,
                "длина " + target.length() + " превышает лимит " + limit));
    }
}
