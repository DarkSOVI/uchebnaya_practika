package locbureau;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Оценка проекта по памяти переводов (алгоритм А2). */
public class ProjectEstimator {
    private final TranslationMemory memory;
    private final double ratePerWord;

    public ProjectEstimator(TranslationMemory memory, double ratePerWord) {
        this.memory = memory;
        this.ratePerWord = ratePerWord;
    }

    public Report estimate(List<Segment> segments) {
        List<SegmentEstimate> items = new ArrayList<>();
        Map<String, Integer> byBand = new LinkedHashMap<>();
        int totalWords = 0;
        double weightedTotal = 0.0;
        for (Segment segment : segments) {
            TranslationMemory.Match match = memory.find(segment.masked());
            MatchBand band = match.target() == null ? MatchBand.NEW : MatchBand.of(match.score());
            double weighted = segment.words() * band.weight();
            items.add(new SegmentEstimate(segment, band, match.target(), weighted));
            byBand.merge(band.label(), segment.words(), Integer::sum);
            totalWords += segment.words();
            weightedTotal += weighted;
        }
        return new Report(items, totalWords, round2(weightedTotal), byBand,
                round2(weightedTotal * ratePerWord));
    }

    static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record SegmentEstimate(Segment segment, MatchBand band, String tmTarget,
                                  double weightedWords) {
    }

    public record Report(List<SegmentEstimate> items, int totalWords, double weightedWords,
                         Map<String, Integer> byBand, double cost) {
    }
}
