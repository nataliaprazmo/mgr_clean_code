package tomasz.test.models.categoriesGroup;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import tomasz.test.models.post.Post;

import java.util.ArrayList;
import java.util.List;

// start L2 composite category component
@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "category_type", discriminatorType = DiscriminatorType.STRING)
public abstract class CategoryComponent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts = new ArrayList<>();

    public abstract void display();

    public void add(CategoryComponent component) {
        throw new UnsupportedOperationException("Cannot add to this component.");
    }

    public void remove(CategoryComponent component) {
        throw new UnsupportedOperationException("Cannot remove from this component.");
    }

    public List<CategoryComponent> getChildren() {
        throw new UnsupportedOperationException("This component does not support children.");
    }
}
