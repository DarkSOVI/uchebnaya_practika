package locbureau;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Демонстрационный запуск конвейера А1 - А4 и автоматических тестов. */
public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Tests.run();
        System.out.println();

        System.out.println("=== А1. Разбор ресурсов ===");
        ResourceParser parser = new KeyValueResourceParser();
        ResourceParser.ParseResult parsed = parser.parse(SampleData.RESOURCE);
        System.out.println("Загружено сегментов: " + parsed.segments().size());
        for (ResourceParser.ParseError e : parsed.errors()) {
            System.out.println("  Ошибка в строке " + e.line() + ": " + e.message());
        }

        System.out.println("\n=== А2. Оценка по памяти переводов ===");
        ProjectEstimator estimator = new ProjectEstimator(SampleData.memory(), 2.0);
        ProjectEstimator.Report report = estimator.estimate(parsed.segments());
        System.out.println("Всего слов: " + report.totalWords()
                + ", к оплате (взвешенно): " + report.weightedWords());
        System.out.println("Распределение по совпадениям: " + format(report.byBand()));
        System.out.println("Стоимость перевода на один язык: " + report.cost() + " у.е.");

        System.out.println("\n=== А3. Распределение заданий ===");
        List<Batch> batches = new BatchSplitter(10.0).split(report.items());
        System.out.println("Сформировано пакетов: " + batches.size());
        Scheduler.Plan plan = new LptScheduler()
                .assign(batches, List.of("ru", "de", "fr"), SampleData.translators(), 3);
        for (Scheduler.Assignment a : plan.assignments()) {
            System.out.println(String.format("  [%s] пакет %d: %-11s объём %5s, готово на %s дн.",
                    a.lang(), a.batch(), a.translator(), a.volume(), a.finishDay()));
        }
        plan.problems().forEach(p -> System.out.println("  Предупреждение: " + p));

        System.out.println("\n=== А4. Проверка качества (ru) ===");
        QualityValidator validator = new QualityValidator(List.of(
                new PlaceholderCheck(), new TagCheck(), new LengthCheck(1.5),
                new TermCheck(SampleData.glossary())));
        QualityValidator.Report quality =
                validator.validate(parsed.segments(), SampleData.translationsRu());
        for (QualityCheck.Defect d : quality.defects()) {
            System.out.println(String.format("  %-16s %-12s %s", d.key(), d.code(), d.message()));
        }
        System.out.println("Проверено: " + quality.checked() + ", с дефектами: "
                + quality.withDefects() + " (" + quality.defectRatePercent() + " %)");
    }

    /** Вывод словаря в том же виде, что и в Python-версии. */
    private static String format(Map<String, Integer> map) {
        return map.entrySet().stream().map(e -> "'" + e.getKey() + "': " + e.getValue())
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
