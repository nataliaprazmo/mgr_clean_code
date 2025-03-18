package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tomasz.test.exceptions.CategoryException;
import tomasz.test.models.Category;
import tomasz.test.models.categoriesGroup.CategoryComponent;
import tomasz.test.models.categoriesGroup.CategoryGroup;
import tomasz.test.models.factories.CategoryFactory;
import tomasz.test.services.CategoryService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/categories")
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/category-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        // usage L1 Factory 4
        model.addAttribute("category", CategoryFactory.createDefaultCategory());
        return "categories/category-form";
    }

    @PostMapping("/create")
    public String createCategory(@Valid @ModelAttribute Category category,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        try {
            if (result.hasErrors()) {
                return "categories/category-form";
            }
            if (category.getName().trim().isEmpty()) {
                throw CategoryException.invalidName();
            }
            categoryService.save(category);
            return "redirect:/categories";
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "categories/category-form";
        }
    }

    //    usage L2 composite - create category group
    @GetMapping("/group/create")
    public String showCreateGroupForm(Model model) {
        model.addAttribute("categoryGroup", new CategoryGroup());
        model.addAttribute("categories", categoryService.findAll()); // List of existing categories to add as children
        return "categories/category-group-form";
    }

    @PostMapping("/group/create")
    public String createCategoryGroup(@Valid @ModelAttribute("categoryGroup") CategoryGroup categoryGroup,
                                      BindingResult result,
                                      @RequestParam(required = false) List<Long> childCategoryIds,
                                      RedirectAttributes redirectAttributes) {
        try {
            if (result.hasErrors()) {
                return "categories/category-group-form";
            }
            if (categoryGroup.getName().trim().isEmpty()) {
                throw CategoryException.invalidName();
            }

            // Add child categories to the group
            if (childCategoryIds != null && !childCategoryIds.isEmpty()) {
                for (Long childId : childCategoryIds) {
                    CategoryComponent child = categoryService.findById(childId)
                            .orElseThrow(CategoryException::notFound);
                    categoryGroup.add(child);
                }
            }

            categoryService.save(categoryGroup);
            redirectAttributes.addFlashAttribute("message", "Category group created successfully");
            return "redirect:/categories";
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "categories/category-group-form";
        }
    }

    //    usage L1 prototype
    @GetMapping("/duplicate/{id}")
    public String duplicateCategory(@PathVariable Long id, Model model) {
//        try {
//            Category originalCategory = categoryService.findById(id)
//                    .orElseThrow(CategoryException::notFound);
//
//            Category duplicatedCategory = originalCategory.clone();
//            duplicatedCategory.setName("Copy of " + duplicatedCategory.getName());
//
//            categoryService.save(duplicatedCategory);
//        usage L2 composite duplicae for category group
        try {
            // Fetch the original category or category group
            CategoryComponent originalComponent = categoryService.findById(id)
                    .orElseThrow(CategoryException::notFound);

            // Check if the original component is a Category or CategoryGroup
            if (originalComponent instanceof Category) {
                // Handle duplication for Category (leaf)
                Category originalCategory = (Category) originalComponent;
                Category duplicatedCategory = originalCategory.clone();
                duplicatedCategory.setName("Copy of " + duplicatedCategory.getName());
                categoryService.save(duplicatedCategory);
            } else if (originalComponent instanceof CategoryGroup) {
                // Handle duplication for CategoryGroup (composite)
                CategoryGroup originalGroup = (CategoryGroup) originalComponent;
                CategoryGroup duplicatedGroup = new CategoryGroup();
                duplicatedGroup.setName("Copy of " + originalGroup.getName());

                // Save the duplicated group
                categoryService.save(duplicatedGroup);
            }
            model.addAttribute("message", "Category duplicated successfully");
            return "redirect:/categories";
        } catch (CategoryException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/categories";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        return categoryService.findById(id)
                .map(category -> {
                    model.addAttribute("category", category);
                    return "categories/category-form";
                })
                .orElse("redirect:/categories");
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Long id, @Valid @ModelAttribute Category category,
                                 BindingResult result) {
        if (result.hasErrors()) {
            return "categories/category-form";
        }
        category.setId(id);
        categoryService.save(category);
        return "redirect:/categories";
    }

    //    L2 composite - edit category group
    @GetMapping("/group/edit/{id}")
    public String showEditGroupForm(@PathVariable Long id, Model model) {
        return categoryService.findById(id)
                .map(categoryGroup -> {
                    if (categoryGroup instanceof CategoryGroup) {
                        model.addAttribute("categoryGroup", categoryGroup);
                        model.addAttribute("categories", categoryService.findAll()); // List of existing categories
                        return "categories/category-group-form";
                    } else {
                        throw new RuntimeException("Selected category is not a group.");
                    }
                })
                .orElse("redirect:/categories");
    }

    @PostMapping("/group/edit/{id}")
    public String updateCategoryGroup(@PathVariable Long id,
                                      @Valid @ModelAttribute("categoryGroup") CategoryGroup categoryGroup,
                                      BindingResult result,
                                      @RequestParam(required = false) List<Long> childCategoryIds,
                                      RedirectAttributes redirectAttributes) {
        try {
            if (result.hasErrors()) {
                return "categories/category-group-form";
            }

            // Fetch the existing category group
            CategoryGroup existingGroup = (CategoryGroup) categoryService.findById(id)
                    .orElseThrow(CategoryException::notFound);

            // Update the group's name
            existingGroup.setName(categoryGroup.getName());

            // Clear existing children and add new ones
            existingGroup.getChildren().clear();
            if (childCategoryIds != null && !childCategoryIds.isEmpty()) {
                for (Long childId : childCategoryIds) {
                    CategoryComponent child = categoryService.findById(childId)
                            .orElseThrow(CategoryException::notFound);
                    existingGroup.add(child);
                }
            }

            categoryService.save(existingGroup);
            redirectAttributes.addFlashAttribute("message", "Category group updated successfully");
            return "redirect:/categories";
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "categories/category-group-form";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            return "redirect:/categories";
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/categories";
        }
    }

    //    usage L2 composite - delete category group
    @GetMapping("/group/delete/{id}")
    public String deleteCategoryGroup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Category group deleted successfully");
            return "redirect:/categories";
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/categories";
        }
    }
}
