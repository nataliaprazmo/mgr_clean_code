package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.categoriesGroup.CategoryComponent;
import tomasz.test.repositories.categoryRepository.CategoryRepository;
import tomasz.test.services.CategoryService;

import java.util.List;
import java.util.Optional;

//L2 composite changed all Category to CategoryComponent
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
//  public List<Category> findAll() {
//    return categoryRepository.findAll();
//  }
    public List<CategoryComponent> findAll() {
        return categoryRepository.findAll();
    }

    @Override
//  public Optional<Category> findByName(String name) {
//    return categoryRepository.findByName(name);
//  }
    public Optional<CategoryComponent> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    @Override
//  public Optional<Category> findById(Long id) {
//    return categoryRepository.findById(id);
//  }
    public Optional<CategoryComponent> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
//  public Category save(Category category) {
//    return categoryRepository.save(category);
//  }
    public CategoryComponent save(CategoryComponent category) {
        return categoryRepository.save(category);
    }

    @Override
    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    @Override
    public long count() {
        return categoryRepository.count();
    }
}
