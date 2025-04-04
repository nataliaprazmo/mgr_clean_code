package tomasz.test.repositories.category;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.category.CategoryComponent;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryComponent, Long> {
    //  Optional<Category> findByName(String name);
    //  L2 composite changes
    Optional<CategoryComponent> findByName(String name);
}