package tomasz.test.models.tags;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

// start L2 composite tag composite
@Entity
@DiscriminatorValue("TAG_GROUP")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TagGroup extends TagComponent {

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "parent_id")
    @Builder.Default
    private List<TagComponent> children = new ArrayList<>();

    private String description;

    @Override
    public void add(TagComponent tagComponent) {
        children.add(tagComponent);
    }

    @Override
    public void remove(TagComponent tagComponent) {
        children.remove(tagComponent);
    }

    @Override
    public Collection<TagComponent> getChildren() {
        return children;
    }

    @Override
    public boolean isComposite() {
        return true;
    }
}
