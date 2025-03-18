package tomasz.test.models.categoriesGroup;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// L2 composite
// composite
@Entity
@DiscriminatorValue("CATEGORY_GROUP")
public class CategoryGroup extends CategoryComponent {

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
}
