package locbureau;

/** Мера сходства двух строк в диапазоне [0; 1]. */
public interface SimilarityMetric {

    double similarity(String a, String b);
}
