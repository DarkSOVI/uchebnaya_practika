package locbureau;

import java.util.List;

/** Разбор файла строковых ресурсов (алгоритм А1). */
public interface ResourceParser {

    ParseResult parse(String text);

    record ParseError(int line, String message) {
    }

    record ParseResult(List<Segment> segments, List<ParseError> errors) {
    }
}
