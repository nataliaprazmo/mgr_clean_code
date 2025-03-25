package tomasz.test.renderers;

//start L2 Bridge 1
//Abstrakcja we wzorcu Bridge - definiuje wysokopoziomowy interfejs renderowania
//Zawiera referencję do implementacji renderowania
public abstract class ContentRenderer {
    protected RenderingImplementation impl;

    public ContentRenderer(RenderingImplementation impl) {
        this.impl = impl;
    }

    public abstract String render(String content);
}
// Koniec, L2 Bridge 1
