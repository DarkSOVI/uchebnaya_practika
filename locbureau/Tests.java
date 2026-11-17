package locbureau;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Автоматические тесты алгоритмов (без внешних библиотек). */
public final class Tests {

    private Tests() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Тест не пройден: " + message);
        }
    }

    public static void run() {
        var parsed = new KeyValueResourceParser().parse(SampleData.RESOURCE);
        List<Segment> segs = parsed.segments();
        check(segs.size() == 10 && parsed.errors().size() == 2, "А1: сегменты и ошибки");
        check(segs.get(2).placeholders().equals(List.of("{0}", "{1}")) && segs.get(2).words() == 1,
                "А1: плейсхолдеры и число слов");

        var metric = new LevenshteinSimilarity();
        check(metric.distance("kitten", "sitting") == 3, "А2: расстояние Левенштейна");
        check(metric.similarity("abc", "abc") == 1.0, "А2: сходство равных строк");
        check(TagCheck.balanced("<b>a</b>") && !TagCheck.balanced("<b>a<i></b></i>"),
                "А4: вложенность тегов");

        var report = new ProjectEstimator(SampleData.memory(), 2.0).estimate(segs);
        check(report.items().get(0).band() == MatchBand.EXACT, "А2: точное совпадение");
        check(report.weightedWords() <= report.totalWords(), "А2: взвешенный объём");

        List<Batch> batches = new BatchSplitter(10.0).split(report.items());
        double sum = batches.stream().mapToDouble(Batch::volume).sum();
        check(Math.abs(sum - report.weightedWords()) < 0.01, "А3: сумма объёмов пакетов");
        var plan = new LptScheduler().assign(batches, List.of("ru"), SampleData.translators(), 10);
        Set<Integer> assigned = plan.assignments().stream()
                .map(Scheduler.Assignment::batch).collect(Collectors.toSet());
        check(assigned.size() == batches.size(), "А3: полнота назначения пакетов");

        var validator = new QualityValidator(List.of(new PlaceholderCheck(), new TagCheck(),
                new LengthCheck(1.5), new TermCheck(SampleData.glossary())));
        var quality = validator.validate(segs, SampleData.translationsRu());
        Set<String> codes = quality.defects().stream()
                .map(QualityCheck.Defect::code).collect(Collectors.toSet());
        check(codes.equals(Set.of("PLACEHOLDER", "MISSING", "TERM", "TAGS")), "А4: набор дефектов");
        check(quality.withDefects() == 4, "А4: число сегментов с дефектами");
        System.out.println("Все тесты пройдены.");
    }
}
