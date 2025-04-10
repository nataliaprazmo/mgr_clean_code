package tomasz.test.factory;

import tomasz.test.models.category.Category;

import java.util.ArrayList;

//start L1 Factory 4
//Prosta fabryka do tworzenia instancji kategorii
//Implementacja wzorca Simple Factory - centralizacja tworzenia obiektów jednego typu
//Używane w: DataInitializer, CategoryController
public class CategoryFactory {
    // Stała dla nazwy domyślnej kategorii zamiast magicznego ciągu
    private static final String DEFAULT_CATEGORY_NAME = "Uncategorized";

    // wydzielenie różnych funkcjonalności do funkcji
    public static Category createCategory(String name) {
        Category category = new Category();
//        category.setName(name);
//        category.setPosts(new ArrayList<>());
        initializeCategory(category, name);
        return category;
    }

    // T9 jedna rola funkcji
    private static void initializeCategory(Category category, String name) {
        category.setName(name);
        category.setPosts(new ArrayList<>());
    }

    public static Category createDefaultCategory() {
        return createCategory(DEFAULT_CATEGORY_NAME);
    }
}
// Koniec, L1 Factory 4
