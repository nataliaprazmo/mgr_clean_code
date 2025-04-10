package tomasz.test.renderers;

//start L2 Bridge 5
//Konkretna implementacja renderowania - sanityzuje i renderuje zawartość HTML
//Zapobiega atakom XSS przez czyszczenie niebezpiecznych tagów HTML i skryptów
public class SanitizedHtmlRenderer implements RenderingImplementation {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String CONTENT_WRAPPER_DIV = "<div class=\"rendered-content sanitized-content\">%s</div>";
    private static final String EMPTY_STRING = "";

    // Niebezpieczne tagi i atrybuty do usunięcia
    private static final String SCRIPT_TAG_PATTERN = "<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>";
    private static final String IFRAME_TAG_PATTERN = "<iframe\\b.*?</iframe>";
    private static final String OBJECT_TAG_PATTERN = "<object\\b.*?</object>";
    private static final String EMBED_TAG_PATTERN = "<embed\\b.*?</embed>";
    private static final String JAVASCRIPT_URL_PATTERN = "javascript:";
    private static final String ONERROR_PATTERN = "onerror=";
    private static final String ONCLICK_PATTERN = "onclick=";
    private static final String ONLOAD_PATTERN = "onload=";
    private static final String ALL_EVENT_HANDLERS_PATTERN = "on\\w+=";

    @Override
    public String renderContent(String content) {
        String sanitized = sanitizeHtml(content);
        return wrapContentInDiv(sanitized);
    }

//    private String basicHtmlSanitize(String content) {
//        if (content == null) {
//            return "";
//        }
//
//        // Usuń najpopularniejsze tagi, które mogą służyć do ataków XSS
//        String sanitized = content.replaceAll("<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>", "") // Usuń skrypty
//                .replaceAll("<iframe\\b.*?</iframe>", "") // Usuń iframe
//                .replaceAll("<object\\b.*?</object>", "") // Usuń object
//                .replaceAll("<embed\\b.*?</embed>", "") // Usuń embed
//                .replaceAll("javascript:", "") // Usuń javascript: URLs
//                .replaceAll("onerror=", "") // Usuń obsługę błędów
//                .replaceAll("onclick=", "") // Usuń obsługę kliknięć
//                .replaceAll("onload=", "") // Usuń obsługę ładowania
//                .replaceAll("on\\w+=", ""); // Usuń inne zdarzenia on*
//
//        return sanitized;
//    }

    // T9 znacząca nazwa
    private String sanitizeHtml(String content) {
        if (content == null) {
            return EMPTY_STRING;
        }
        return removeUnsafeTags(content);
    }

    private String removeUnsafeTags(String content) {
        String sanitized = content;
        sanitized = sanitized.replaceAll(SCRIPT_TAG_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(IFRAME_TAG_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(OBJECT_TAG_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(EMBED_TAG_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(JAVASCRIPT_URL_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(ONERROR_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(ONCLICK_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(ONLOAD_PATTERN, EMPTY_STRING);
        sanitized = sanitized.replaceAll(ALL_EVENT_HANDLERS_PATTERN, EMPTY_STRING);
        return sanitized;
    }

    private String wrapContentInDiv(String content) {
        return String.format(CONTENT_WRAPPER_DIV, content);
    }
}
// Koniec, L2 Bridge 5
