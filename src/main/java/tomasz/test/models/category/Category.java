package tomasz.test.models.category;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;
import tomasz.test.utils.Prototype;

// start L2 composite category leaf
@DiscriminatorValue("CATEGORY")
@SuperBuilder
@AllArgsConstructor
@Entity
@Data
public class Category extends CategoryComponent implements Prototype<Category> {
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