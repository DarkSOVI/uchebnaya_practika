package locbureau;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Разбор формата «КЛЮЧ=Текст». Сложность O(N), N - число символов файла. */
public class KeyValueResourceParser implements ResourceParser {

    @Override
    public ParseResult parse(String text) {
        List<Segment> segments = new ArrayList<>();
        List<ParseError> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        List<String> lines = text.lines().toList();
        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (!line.contains("=")) {
                errors.add(new ParseError(lineNo, "отсутствует разделитель '='"));
                continue;
            }
            String[] parts = line.split("=", 2);
            String key = parts[0].strip();
            String value = parts[1].strip();
            if (key.isEmpty()) {
                errors.add(new ParseError(lineNo, "пустой ключ"));
            } else if (value.isEmpty()) {
                errors.add(new ParseError(lineNo, "пустое значение у ключа " + key));
            } else if (!seen.add(key)) {
                errors.add(new ParseError(lineNo, "повторяющийся ключ " + key));
            } else {
                String masked = Placeholders.mask(value);
                segments.add(new Segment(key, value, masked, Placeholders.find(value),
                        Placeholders.countWords(masked), null));
            }
        }
        return new ParseResult(segments, errors);
    }
}
