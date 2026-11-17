package locbureau;

/** Базовый класс проверок: хранит код дефекта и создаёт объекты Defect. */
public abstract class BaseCheck implements QualityCheck {
    private final String code;

    protected BaseCheck(String code) {
        this.code = code;
    }

    protected Defect defect(Segment segment, String message) {
        return new Defect(segment.key(), code, message);
    }
}
