package tomasz.test.formatters;

import org.springframework.stereotype.Component;

//start L5 Template 2

/**
 * Formatter do formatowania komentarzy
 */
@Component
public class CommentFormatter extends ContentFormatter {
    // T9 wyeliminowanie magicznej liczby
    private static final int MAX_COMMENT_LENGTH = 1000;
    private static final int TRUNCATED_LENGTH = 997;
    private static final String TRUNCATION_SUFFIX = "...";

//    protected String processContent(String content) {
//        // Maksymalna długość komentarza
//        if (content.length() > 1000) {
//            content = content.substring(0, 997) + "...";
//        }
//        return content;
//    }

    @Override
    protected String processContent(String content) {
        return truncateLongContent(content);
    }

    // T9 jedna rola funkcji
    private String truncateLongContent(String content) {
        if (content.length() > MAX_COMMENT_LENGTH) {
            return content.substring(0, TRUNCATED_LENGTH) + TRUNCATION_SUFFIX;
        }
        return content;
    }

//    protected String applyFormatting(String content) {
//        // Przekształca proste emotikony na emoji Unicode
//        content = content.replace(":)", "😊");
//        content = content.replace(":(", "😢");
//        content = content.replace(":D", "😀");
//
//        // Podkreśla linki
//        content = content.replaceAll("(https?://[^\\s]+)", "<a href=\"$1\">$1</a>");
//
//        return content;
//    }

    @Override
    protected String applyFormatting(String content) {
        String formattedContent = content;
        formattedContent = convertEmoticonsToEmoji(formattedContent);
        formattedContent = highlightLinks(formattedContent);
        return formattedContent;
    }

    // T9 jedna rola funkcji
    private String convertEmoticonsToEmoji(String content) {
        String result = content;
        result = result.replace(":)", "😊");
        result = result.replace(":(", "😢");
        result = result.replace(":D", "😀");
        return result;
    }

    // T9 jedna rola funkcji
    private String highlightLinks(String content) {
        return content.replaceAll("(https?://[^\\s]+)", "<a href=\"$1\">$1</a>");
    }

    @Override
    protected String postProcess(String content) {
        return content;
    }
}
// Koniec, L5 Template 2
