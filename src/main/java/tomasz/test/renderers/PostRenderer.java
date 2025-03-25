package tomasz.test.renderers;

//start L2 Bridge 4
//Rozszerzona abstrakcja - specjalizuje się w renderowaniu treści postów
public class PostRenderer extends ContentRenderer {

    public PostRenderer(RenderingImplementation impl) {
        super(impl);
    }

    @Override
    public String render(String content) {
        return impl.renderContent(content);
    }

    // Dodatkowa metoda specyficzna dla postów - renderowanie fragmentów treści
    public String renderExcerpt(String content, int maxLength) {
        String excerpt = content.length() > maxLength ? content.substring(0, maxLength) + "..." : content;
        return impl.renderContent(excerpt);
    }
}
// Koniec, L2 Bridge 4
