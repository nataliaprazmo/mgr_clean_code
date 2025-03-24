package tomasz.test.repositories.categoryRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.categoriesGroup.CategoryComponent;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryComponent, Long> {
    //  Optional<Category> findByName(String name);
//  L2 composite changes
    Optional<CategoryComponent> findByName(String name);
}