package tomasz.test.services;

import tomasz.test.models.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> findAll();

    Optional<Category> findByName(String name);

    Optional<Category> findById(Long id);

    Category save(Category category);

    void deleteById(Long id);

    long count();
}