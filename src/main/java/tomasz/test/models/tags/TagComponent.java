package tomasz.test.models.tags;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Collection;

// start L2 composite tag component
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tag_type")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public abstract class TagComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //    private String name;
//    for flyweight Tag management
    protected String name;

    public abstract void add(TagComponent tagComponent);

    public abstract void remove(TagComponent tagComponent);

    public abstract Collection<TagComponent> getChildren();

    public abstract boolean isComposite();
}
