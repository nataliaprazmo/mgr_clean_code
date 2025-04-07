package tomasz.test.formatters;

//start L5 Template 1

/**
 * Abstrakcyjna klasa implementująca wzorzec Template Method
 * dla procesu formatowania treści.
 */
public abstract class ContentFormatter {
    public final String formatContent(String content) {
        if (content == null) {
            return "";
        }

        String sanitizedContent = sanitizeInput(content);
        String processedContent = processContent(sanitizedContent);
        String formattedContent = applyFormatting(processedContent);
        return postProcess(formattedContent);
    }

    protected String sanitizeInput(String content) {
        return removeHtmlTags(content);
    }

    private String removeHtmlTags(String content) {
        return content.replaceAll("<[^>]*>", "");
    }

    protected abstract String processContent(String content);

    protected abstract String applyFormatting(String content);

    protected String postProcess(String content) {
        return content;
    }
}
// Koniec, L5 Template 1
