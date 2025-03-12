package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tomasz.test.models.Category;
import tomasz.test.services.CategoryService;
import tomasz.test.exceptions.CategoryException;
import tomasz.test.models.factories.CategoryFactory;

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

    //    usage L1 prototype
    @GetMapping("/duplicate/{id}")
    public String duplicateCategory(@PathVariable Long id, Model model) {
        try {
            Category originalCategory = categoryService.findById(id)
                    .orElseThrow(CategoryException::notFound);

            Category duplicatedCategory = originalCategory.clone();
            duplicatedCategory.setName("Copy of " + duplicatedCategory.getName());

            categoryService.save(duplicatedCategory);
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
}
