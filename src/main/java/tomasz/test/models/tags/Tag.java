package tomasz.test.models.tags;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import tomasz.test.models.post.Post;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

// start L2 composite tag leaf
@Entity
@DiscriminatorValue("TAG")
@Getter
//@Setter // cannot set name field for L3 flyweight
@NoArgsConstructor
//@AllArgsConstructor
@SuperBuilder
public class Tag extends TagComponent {

    @Transient // external condition not directly persisted
    @ManyToMany(mappedBy = "tags", fetch = FetchType.EAGER)
    @Builder.Default
    private Set<Post> posts = new HashSet<>();

    //    for L3 flyweight
    public Tag(String name) {
        this.name = name;
        this.posts = new HashSet<>();
    }

    public void setName(String name) {
        if (this.name != null) {
            throw new IllegalStateException("Tag name cannot be changed after creation");
        }
        this.name = name;
    }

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

    public void addPost(Post post) {
        posts.add(post);
    }

    public void removePost(Post post) {
        posts.remove(post);
    }
}