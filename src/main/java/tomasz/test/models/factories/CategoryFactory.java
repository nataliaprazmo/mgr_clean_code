package tomasz.test.models.factories;

import tomasz.test.models.Category;

import java.util.ArrayList;

//start L1 Factory 4
//Prosta fabryka do tworzenia instancji kategorii
//Implementacja wzorca Simple Factory - centralizacja tworzenia obiektów jednego typu
//Używane w: DataInitializer, CategoryController
public class CategoryFactory {

    public static Category createCategory(String name) {
        Category category = new Category();
        category.setName(name);
        category.setPosts(new ArrayList<>());
        return category;
    }

    // Tworzymy metodę pomocniczą dla kategorii domyślnej
    public static Category createDefaultCategory() {
        return createCategory("Uncategorized");
    }
}
// Koniec, L1 Factory 4
