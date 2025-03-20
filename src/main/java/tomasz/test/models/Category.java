package tomasz.test.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;
import tomasz.test.models.categoriesGroup.CategoryComponent;
import tomasz.test.utils.Prototype;

// start L2 composite category leaf
@DiscriminatorValue("CATEGORY")
@SuperBuilder
@AllArgsConstructor
@Entity
@Data
public class Category extends CategoryComponent implements Prototype<Category> {
    // already in component class
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @NotBlank(message = "Category name is required")
//    private String name;
//
//    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
//    private List<Post> posts = new ArrayList<>();

    // L2 composite
    @Override
    public void display() {
        System.out.println("Category: " + getName());
    }

    // L1 prototype
    @Override
    public Category clone() {
        return Category.builder()
//                .name(this.name) // L2 composite name field is private
                .name(this.getName())
                .build();
    }
}