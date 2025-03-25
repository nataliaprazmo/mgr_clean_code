package tomasz.test.decorators;

//start L2 Decorator 2
//Konkretny Komponent - Dostarcza domyślną implementację
//Reprezentuje podstawowy obiekt, który może być dekorowany
public class DefaultPostContentFormatter implements PostContentFormatter {
    @Override
    public String format(String content) {
        return content; // Zwraca zawartość bez żadnego formatowania
    }
}
// Koniec, L2 Decorator 2
