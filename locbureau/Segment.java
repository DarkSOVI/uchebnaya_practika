package locbureau;

import java.util.List;

/** Сегмент (строка) исходного текста. Неизменяемый объект-значение. */
public record Segment(String key, String text, String masked,
                      List<String> placeholders, int words, Integer maxLength) {

    /** Предельная длина перевода: заданный лимит либо коэффициент расширения. */
    public int lengthLimit(double expansion) {
        return maxLength != null ? maxLength : (int) (text.length() * expansion) + 5;
    }
}
