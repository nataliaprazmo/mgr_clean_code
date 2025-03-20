package tomasz.test.services;

import tomasz.test.models.categoriesGroup.CategoryComponent;

import java.util.List;
import java.util.Optional;

// L2 composite - changed all Category into CategoryComponent
public interface CategoryService {
    //    List<Category> findAll();
    List<CategoryComponent> findAll();

    //    Optional<Category> findByName(String name);
    Optional<CategoryComponent> findByName(String name);

    //    Optional<Category> findById(Long id);
    Optional<CategoryComponent> findById(Long id);

    //    Category save(Category category);
    CategoryComponent save(CategoryComponent category);

    void deleteById(Long id);

    long count();
}