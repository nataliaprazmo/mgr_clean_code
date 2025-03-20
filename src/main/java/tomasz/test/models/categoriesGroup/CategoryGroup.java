package tomasz.test.models.categoriesGroup;

import jakarta.persistence.*;
import tomasz.test.models.Category;
import tomasz.test.utils.Prototype;

import java.util.ArrayList;
import java.util.List;

// start L2 composite category composite
@Entity
@DiscriminatorValue("CATEGORY_GROUP")
public class CategoryGroup extends CategoryComponent implements Prototype<CategoryGroup> {

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    private List<CategoryComponent> children = new ArrayList<>();

    @Override
    public void display() {
        System.out.println("Category Group: " + getName());
        for (CategoryComponent component : children) {
            component.display();
        }
    }

    @Override
    public void add(CategoryComponent component) {
        if (component.equals(this)) {
            throw new IllegalArgumentException("Cannot add a category group to itself");
        }
        children.add(component);
    }

    @Override
    public void remove(CategoryComponent component) {
        children.remove(component);
    }

    @Override
    public List<CategoryComponent> getChildren() {
        return children;
    }

    //    L1 prototype
    @Override
    public CategoryGroup clone() {
        CategoryGroup cloned = new CategoryGroup();
        cloned.setName("Copy of " + this.getName());

        // Deep clone children
        for (CategoryComponent child : this.children) {
            if (child instanceof Category) {
                cloned.add(((Category) child).clone());
            } else if (child instanceof CategoryGroup) {
                cloned.add(((CategoryGroup) child).clone());
            }
        }

        return cloned;
    }
}
