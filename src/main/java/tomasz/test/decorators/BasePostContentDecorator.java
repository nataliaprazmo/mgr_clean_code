package tomasz.test.decorators;

//start L2 Decorator 3
//Bazowy Dekorator - Implementuje interfejs Komponentu i posiada referencję do Komponentu
//Jest to podstawowy dekorator, który będą rozszerzać wszystkie inne dekoratory
public abstract class BasePostContentDecorator implements PostContentFormatter {
    protected PostContentFormatter formatter;

    public BasePostContentDecorator(PostContentFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public String format(String content) {
        // Deleguje formatowanie do owiniętego formatera
        return formatter.format(content);
    }
}
// Koniec, L2 Decorator 3
