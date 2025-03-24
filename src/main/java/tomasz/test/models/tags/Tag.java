package tomasz.test.models.tags;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import lombok.*;
import lombok.experimental.SuperBuilder;
import tomasz.test.models.post.Post;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

// start L2 composite tag leaf
@Entity
@DiscriminatorValue("TAG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Tag extends TagComponent {

    @ManyToMany(mappedBy = "tags", fetch = FetchType.EAGER)
    @Builder.Default
    private Set<Post> posts = new HashSet<>();

    @Override
    public void add(TagComponent tagComponent) {
        throw new UnsupportedOperationException("Cannot add to a leaf Tag");
    }

    @Override
    public void remove(TagComponent tagComponent) {
        throw new UnsupportedOperationException("Cannot remove from a leaf Tag");
    }

    @Override
    public Collection<TagComponent> getChildren() {
        return null;
    }

    @Override
    public boolean isComposite() {
        return false;
    }
}