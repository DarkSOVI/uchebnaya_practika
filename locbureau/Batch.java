package locbureau;

import java.util.List;

/** Пакет сегментов для одного исполнителя. */
public record Batch(int id, List<String> keys, double volume) {
}
