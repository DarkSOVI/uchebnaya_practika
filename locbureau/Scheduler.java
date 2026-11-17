package locbureau;

import java.util.List;

/** Распределение пакетов между исполнителями (алгоритм А3). */
public interface Scheduler {

    Plan assign(List<Batch> batches, List<String> languages,
                List<Translator> staff, int deadlineDays);

    record Assignment(int batch, String lang, String translator,
                      double volume, double finishDay) {
    }

    record Plan(List<Assignment> assignments, List<String> problems) {
    }
}
