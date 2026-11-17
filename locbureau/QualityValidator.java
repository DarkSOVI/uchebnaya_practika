package locbureau;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Автоматическая проверка качества перевода (алгоритм А4). O(n*L*g). */
public class QualityValidator {
    private final List<QualityCheck> checks;

    public QualityValidator(List<QualityCheck> checks) {
        this.checks = List.copyOf(checks);
    }

    public List<QualityCheck.Defect> validateSegment(Segment segment, String target) {
        if (target == null || target.isBlank()) {
            return List.of(new QualityCheck.Defect(segment.key(), "MISSING", "перевод отсутствует"));
        }
        List<QualityCheck.Defect> defects = new ArrayList<>();
        for (QualityCheck check : checks) {
            defects.addAll(check.check(segment, target));
        }
        return defects;
    }

    public Report validate(List<Segment> segments, Map<String, String> translations) {
        List<QualityCheck.Defect> report = new ArrayList<>();
        Set<String> bad = new HashSet<>();
        for (Segment segment : segments) {
            for (QualityCheck.Defect d : validateSegment(segment, translations.get(segment.key()))) {
                report.add(d);
                bad.add(d.key());
            }
        }
        double rate = segments.isEmpty() ? 0.0
                : Math.round(1000.0 * bad.size() / segments.size()) / 10.0;
        return new Report(report, segments.size(), bad.size(), rate);
    }

    public record Report(List<QualityCheck.Defect> defects, int checked,
                         int withDefects, double defectRatePercent) {
    }
}
