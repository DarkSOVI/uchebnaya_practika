package locbureau;

import java.util.Set;

/** Переводчик: владеет языками и имеет производительность (взвешенных слов в день). */
public class Translator extends Employee {
    private final Set<String> languages;
    private final double speed;

    public Translator(String name, Set<String> languages, double speed) {
        super(name);
        this.languages = Set.copyOf(languages);
        this.speed = speed;
    }

    public boolean canTranslate(String language) {
        return languages.contains(language);
    }

    public double getSpeed() {
        return speed;
    }

    @Override
    public String role() {
        return "переводчик";
    }
}
