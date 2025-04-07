package tomasz.test.formatters;

import org.springframework.stereotype.Component;

//start L5 Template 3

/**
 * Formatter do formatowania nazw tagów
 */
@Component
public class TagFormatter extends ContentFormatter {

    @Override
    protected String processContent(String content) {
        return normalizeTagSpaces(content);
    }

    // T9 jedna rola funkcji
    private String normalizeTagSpaces(String content) {
        // Usuń białe znaki z początku i końca
        String trimmedContent = content.trim();

        // Zamień spacje na myślniki
        return trimmedContent.replaceAll("\\s+", "-");
    }

    @Override
    protected String applyFormatting(String content) {
        return sanitizeTagContent(content);
    }

    // T9 jedna rola funkcji
    private String sanitizeTagContent(String content) {
        // Zamień wszystko na małe litery
        String lowercaseContent = content.toLowerCase();

        // Usuń znaki specjalne
        return lowercaseContent.replaceAll("[^a-z0-9\\-]", "");
    }
}
// Koniec, L5 Template 3
