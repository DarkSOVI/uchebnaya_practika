package locbureau;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Память переводов: хеш-индекс для точных совпадений и список для нечётких. */
public class TranslationMemory {
    private final Map<String, String> index = new HashMap<>();
    private final List<Map.Entry<String, String>> entries = new ArrayList<>();
    private final SimilarityMetric metric;
    private final double threshold;

    public TranslationMemory(SimilarityMetric metric, double threshold) {
        this.metric = metric;
        this.threshold = threshold;
    }

    public void add(String source, String target) {
        index.put(source, target);
        entries.add(Map.entry(source, target));
    }

    /** Лучшее совпадение. Худший случай O(m*L^2), при точном совпадении O(L). */
    public Match find(String masked) {
        String exact = index.get(masked);
        if (exact != null) {
            return new Match(1.0, exact);
        }
        double best = 0.0;
        String bestTarget = null;
        for (Map.Entry<String, String> entry : entries) {
            String source = entry.getKey();
            int longest = Math.max(Math.max(source.length(), masked.length()), 1);
            // отсев по длине: d >= ||a| - |b||
            if ((double) Math.abs(source.length() - masked.length()) / longest > 1.0 - threshold) {
                continue;
            }
            double score = metric.similarity(masked, source);
            if (score > best) {
                best = score;
                bestTarget = entry.getValue();
            }
        }
        return best >= threshold ? new Match(best, bestTarget) : new Match(best, null);
    }

    public record Match(double score, String target) {
    }
}
