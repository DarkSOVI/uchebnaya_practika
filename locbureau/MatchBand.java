package locbureau;

/** Полоса совпадения с памятью переводов и вес слов при расчёте оплаты. */
public enum MatchBand {
    EXACT(1.00, 0.1, "100%"),
    HIGH(0.95, 0.3, "95-99%"),
    MEDIUM(0.85, 0.5, "85-94%"),
    LOW(0.75, 0.7, "75-84%"),
    NEW(0.00, 1.0, "новое");

    private final double lowerBound;
    private final double weight;
    private final String label;

    MatchBand(double lowerBound, double weight, String label) {
        this.lowerBound = lowerBound;
        this.weight = weight;
        this.label = label;
    }

    public double weight() {
        return weight;
    }

    public String label() {
        return label;
    }

    /** Полоса по значению сходства. O(1). */
    public static MatchBand of(double score) {
        for (MatchBand band : values()) {
            if (score >= band.lowerBound) {
                return band;
            }
        }
        return NEW;
    }
}
