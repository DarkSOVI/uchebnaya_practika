package locbureau;

import java.util.List;

/** Одна автоматическая проверка перевода сегмента (стратегия). */
public interface QualityCheck {

    List<Defect> check(Segment segment, String target);

    /** Дефект перевода: ключ строки, код и сообщение. */
    record Defect(String key, String code, String message) {
    }
}
