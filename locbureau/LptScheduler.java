package locbureau;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.PriorityQueue;

/**
 * Жадное правило LPT: крупные пакеты раздаются первыми, каждый - исполнителю,
 * который освободится раньше всех (двоичная куча).
 * Сложность: O(n + b log b + p (k + b log k)).
 */
public class LptScheduler implements Scheduler {

    @Override
    public Plan assign(List<Batch> batches, List<String> languages,
                       List<Translator> translators, int deadlineDays) {
        List<Batch> ordered = new ArrayList<>(batches);
        ordered.sort(Comparator.comparingDouble(Batch::volume).reversed());
        List<Assignment> assignments = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        for (String lang : languages) {
            List<Translator> staff = translators.stream()
                    .filter(t -> t.canTranslate(lang)).toList();
            if (staff.isEmpty()) {
                problems.add("нет исполнителей для языка " + lang);
                continue;
            }
            double[] loads = new double[staff.size()];
            // элемент кучи: {время готовности, номер исполнителя}
            PriorityQueue<double[]> heap = new PriorityQueue<>(
                    Comparator.<double[]>comparingDouble(e -> e[0]).thenComparingDouble(e -> e[1]));
            for (int i = 0; i < staff.size(); i++) {
                heap.add(new double[] {0.0, i});
            }
            double last = 0.0;
            for (Batch batch : ordered) {
                int i = (int) heap.poll()[1];
                loads[i] += batch.volume();
                double finish = loads[i] / staff.get(i).getSpeed();
                heap.add(new double[] {finish, i});
                last = Math.max(last, finish);
                assignments.add(new Assignment(batch.id(), lang, staff.get(i).getName(),
                        ProjectEstimator.round2(batch.volume()), ProjectEstimator.round2(finish)));
            }
            if (last > deadlineDays) {
                problems.add(String.format(Locale.ROOT,
                        "язык %s: срок %.1f дн. превышает %d дн.", lang, last, deadlineDays));
            }
        }
        return new Plan(assignments, problems);
    }
}
