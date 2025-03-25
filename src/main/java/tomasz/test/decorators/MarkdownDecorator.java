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
        return formatMarkdown(formattedContent);
    }

    private String formatMarkdown(String content) {
        // Prosta konwersja markdown - w rzeczywistej aplikacji użylibyśmy biblioteki
        // jak commonmark
        // Konwersja nagłówków
        content = content.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");
        content = content.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
        content = content.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");

        // Konwersja pogrubienia
        content = content.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");

        // Konwersja kursywy
        content = content.replaceAll("\\*(.+?)\\*", "<em>$1</em>");

        // Konwersja linków
        content = content.replaceAll("\\[(.+?)\\]\\((.+?)\\)", "<a href=\"$2\">$1</a>");

        // Konwersja podstawowych list
        content = content.replaceAll("(?m)^- (.+)$", "<li>$1</li>");

        return content;
    }
}
// Koniec, L2 Decorator 4
