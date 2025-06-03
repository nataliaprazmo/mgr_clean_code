package tomasz.test.decorators;

//start L2 Decorator 4
//Konkretny Dekorator - Dodaje funkcjonalność formatowania Markdown
//Dodaje funkcjonalność konwersji podstawowego markdown do HTML
public class MarkdownDecorator extends BasePostContentDecorator {

    public MarkdownDecorator(PostContentFormatter formatter) {
        super(formatter);
    }

    @Override
    public String format(String content) {
        String formattedContent = super.format(content);
        return applyMarkdownFormatting(formattedContent);
    }

//    private String formatMarkdown(String content) {
//        // Prosta konwersja markdown - w rzeczywistej aplikacji użylibyśmy biblioteki
//        // jak commonmark
//        // Konwersja nagłówków
//        content = content.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");
//        content = content.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
//        content = content.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");
//
//        // Konwersja pogrubienia
//        content = content.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
//
//        // Konwersja kursywy
//        content = content.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
//
//        // Konwersja linków
//        content = content.replaceAll("\\[(.+?)\\]\\((.+?)\\)", "<a href=\"$2\">$1</a>");
//
//        // Konwersja podstawowych list
//        content = content.replaceAll("(?m)^- (.+)$", "<li>$1</li>");
//
//        return content;
//    }

    // T9 znacząca nazwa
    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    // private String formatMarkdown(String content) {
    private String applyMarkdownFormatting(String content) {
        String formattedContent = content;
        formattedContent = convertHeadings(formattedContent);
        formattedContent = convertTextStyles(formattedContent);
        formattedContent = convertLinks(formattedContent);
        formattedContent = convertLists(formattedContent);

        return formattedContent;
    }

    // T9 jedna rola funkcji
    private String convertHeadings(String content) {
        String result = content;
        result = result.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");
        result = result.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
        result = result.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");
        return result;
    }

    // T9 jedna rola funkcji
    private String convertTextStyles(String content) {
        String result = content;
        // pogrubienie
        result = result.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        // kursywa
        result = result.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
        return result;
    }

    // T9 jedna rola funkcji
    private String convertLinks(String content) {
        return content.replaceAll("\\[(.+?)\\]\\((.+?)\\)", "<a href=\"$2\">$1</a>");
    }

    // T9 jedna rola funkcji
    private String convertLists(String content) {
        return content.replaceAll("(?m)^- (.+)$", "<li>$1</li>");
    }
}
// Koniec, L2 Decorator 4
