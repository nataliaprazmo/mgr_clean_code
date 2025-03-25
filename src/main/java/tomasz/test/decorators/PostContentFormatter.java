package tomasz.test.decorators;

//start L2 Decorator 1
//Interfejs dla formaterów treści - Komponent we wzorcu Dekoratora
//Ustanawia podstawowy interfejs, który będą implementować zarówno konkretne komponenty jak i dekoratory
public interface PostContentFormatter {
    String format(String content);
}
// Koniec, L2 Decorator 1
