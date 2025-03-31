package tomasz.test.formatters;

import org.springframework.stereotype.Component;

//start L5 Template 2
/**
 * Formatter do formatowania komentarzy
 */
@Component
public class CommentFormatter extends ContentFormatter {

  @Override
  protected String processContent(String content) {
    // Maksymalna długość komentarza
    if (content.length() > 1000) {
      content = content.substring(0, 997) + "...";
    }
    return content;
  }

  @Override
  protected String applyFormatting(String content) {
    // Przekształca proste emotikony na emoji Unicode
    content = content.replace(":)", "😊");
    content = content.replace(":(", "😢");
    content = content.replace(":D", "😀");

    // Podkreśla linki
    content = content.replaceAll("(https?://[^\\s]+)", "<a href=\"$1\">$1</a>");

    return content;
  }

  @Override
  protected String postProcess(String content) {
    // Dodaj sygnaturę czasową na końcu
    return content + "\n<em>Sformatowano dla lepszej czytelności</em>";
  }
}
// Koniec, L5 Template 2
