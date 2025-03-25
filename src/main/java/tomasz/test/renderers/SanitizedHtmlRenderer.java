package tomasz.test.renderers;

//start L2 Bridge 5
//Konkretna implementacja renderowania - sanityzuje i renderuje zawartość HTML
//Zapobiega atakom XSS przez czyszczenie niebezpiecznych tagów HTML i skryptów
public class SanitizedHtmlRenderer implements RenderingImplementation {
    @Override
    public String renderContent(String content) {
        // Podstawowa sanityzacja HTML bez użycia zewnętrznych bibliotek
        String sanitized = basicHtmlSanitize(content);

        // Dodaj klasę CSS dla spójnego stylu
        return "<div class=\"rendered-content sanitized-content\">" + sanitized + "</div>";
    }

    private String basicHtmlSanitize(String content) {
        if (content == null) {
            return "";
        }

        // Usuń najpopularniejsze tagi, które mogą służyć do ataków XSS
        String sanitized = content.replaceAll("<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>", "") // Usuń skrypty
                .replaceAll("<iframe\\b.*?</iframe>", "") // Usuń iframe
                .replaceAll("<object\\b.*?</object>", "") // Usuń object
                .replaceAll("<embed\\b.*?</embed>", "") // Usuń embed
                .replaceAll("javascript:", "") // Usuń javascript: URLs
                .replaceAll("onerror=", "") // Usuń obsługę błędów
                .replaceAll("onclick=", "") // Usuń obsługę kliknięć
                .replaceAll("onload=", "") // Usuń obsługę ładowania
                .replaceAll("on\\w+=", ""); // Usuń inne zdarzenia on*

        return sanitized;
    }
}
// Koniec, L2 Bridge 5
