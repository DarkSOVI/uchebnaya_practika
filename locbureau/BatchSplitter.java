package locbureau;

import java.util.ArrayList;
import java.util.List;

/** Нарезка сегментов на пакеты по взвешенному объёму. O(n). */
public class BatchSplitter {
    private final double limit;

    public BatchSplitter(double limit) {
        this.limit = limit;
    }

    public List<Batch> split(List<ProjectEstimator.SegmentEstimate> items) {
        List<Batch> batches = new ArrayList<>();
        List<String> current = new ArrayList<>();
        double volume = 0.0;
        for (ProjectEstimator.SegmentEstimate item : items) {
            if (!current.isEmpty() && volume + item.weightedWords() > limit) {
                batches.add(new Batch(batches.size() + 1, current, volume));
                current = new ArrayList<>();
                volume = 0.0;
            }
            current.add(item.segment().key());
            volume += item.weightedWords();
        }
        if (!current.isEmpty()) {
            batches.add(new Batch(batches.size() + 1, current, volume));
        }
        return batches;
    }
}
