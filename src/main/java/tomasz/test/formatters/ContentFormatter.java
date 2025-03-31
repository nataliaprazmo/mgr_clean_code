package tomasz.test.formatters;

//start L5 Template 1
/**
 * Abstrakcyjna klasa implementująca wzorzec Template Method
 * dla procesu formatowania treści.
 */
public abstract class ContentFormatter {

  /**
   * Metoda szablonowa definiująca pełny proces formatowania treści.
   * Ta metoda nie powinna być nadpisywana przez podklasy.
   * 
   * @param content Treść do sformatowania
   * @return Sformatowana treść
   */
  public final String formatContent(String content) {
    if (content == null) {
      return "";
    }

    String sanitizedContent = sanitizeInput(content);
    String processedContent = processContent(sanitizedContent);
    String formattedContent = applyFormatting(processedContent);
    return postProcess(formattedContent);
  }

  /**
   * Czyści dane wejściowe z potencjalnie niebezpiecznych elementów
   */
  protected String sanitizeInput(String content) {
    // Domyślna implementacja - usuwa tagi HTML
    return content.replaceAll("<[^>]*>", "");
  }

  /**
   * Metoda abstrakcyjna do przetwarzania zawartości - musi być zaimplementowana
   * przez podklasy
   */
  protected abstract String processContent(String content);

  /**
   * Metoda abstrakcyjna do zastosowania formatowania - musi być zaimplementowana
   * przez podklasy
   */
  protected abstract String applyFormatting(String content);

  /**
   * Hook method - opcjonalna metoda wykończeniowa, może być nadpisana przez
   * podklasy
   */
  protected String postProcess(String content) {
    return content; // Domyślnie nic nie zmienia
  }
}
// Koniec, L5 Template 1
