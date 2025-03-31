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
    // Usuń białe znaki z początku i końca
    content = content.trim();

    // Zamień spacje na myślniki
    content = content.replaceAll("\\s+", "-");

    return content;
  }

  @Override
  protected String applyFormatting(String content) {
    // Zamień wszystko na małe litery
    content = content.toLowerCase();

    // Usuń znaki specjalne
    content = content.replaceAll("[^a-z0-9\\-]", "");

    return content;
  }
}
// Koniec, L5 Template 3
