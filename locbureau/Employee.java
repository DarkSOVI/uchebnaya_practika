package locbureau;

/** Сотрудник бюро: базовый класс иерархии. */
public abstract class Employee {
    private final String name;

    protected Employee(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Роль сотрудника (полиморфный метод). */
    public abstract String role();

    @Override
    public String toString() {
        return role() + " " + name;
    }
}
