package tomasz.test.models.post;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.Category;
import tomasz.test.models.Like;
import tomasz.test.models.user.User;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.tags.Tag;
import tomasz.test.utils.Prototype;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
//public class Post {
public class Post implements Prototype<Post> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title cannot be blank.")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters.")
    private String title;

    @Lob
    @NotBlank(message = "Content cannot be blank.")
    private String content;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // Który użytkownik stworzył post
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User author;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<tomasz.test.models.Like> likes = new HashSet<>();

    public int getLikesCount() {
        return (int) likes.stream().filter(tomasz.test.models.Like::isLike).count();
    }

    public int getDislikesCount() {
        return (int) likes.stream().filter(like -> !like.isLike()).count();
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    // L2 composite implemmentation
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "post_id")
    @Builder.Default
    private List<CommentComponent> comments = new ArrayList<>();

    public void addComment(CommentComponent comment) {
        if (comment instanceof Comment) {
            comments.add(comment);
            ((Comment) comment).setPost(this);
        } else {
            throw new IllegalArgumentException("Only Comment type components can be added directly to a Post");
        }
    }

    public void removeComment(CommentComponent comment) {
        if (comments.remove(comment) && comment instanceof Comment) {
            ((Comment) comment).setPost(null);
        }
    }

    //    usage L2 composite tags
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<Tag> tags = new HashSet<>();

    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getPosts().add(this);
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getPosts().remove(this);
    }

    // start L1 builder
    public static class PostBuilder {
        private Long id;
        private String title;
        private String content;
        private Category category;
        private User author;
        private LocalDateTime createdAt;
        private Set<Like> likes = new HashSet<>();
        //        usage L2 composite tag
        private Set<Tag> tags = new HashSet<>();

        public PostBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PostBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PostBuilder tags(Set<Tag> tags) {
            this.tags = tags;
            return this;
        }

        public PostBuilder addTag(Tag tag) {
            this.tags.add(tag);
            return this;
        }

        public Post build() {
            validate();

            Post post = new Post();
            if (id != null) {
                post.setId(id);  // set the ID if it exists
            }
            post.setTitle(title);
            post.setContent(content);
            post.setCategory(category);
            post.setAuthor(author);
            post.setLikes(likes);
            post.setTags(tags);

            if (createdAt != null) {
                post.setCreatedAt(createdAt);
            }

            return post;
        }

        public Post buildDraft() {
            if (title != null && !title.contains("(Draft)")) {
                title = "(Draft) " + title;
            }
            return build();
        }

        private void validate() {
            if (title == null || title.isBlank()) {
                throw PostException.fromMessage("Title cannot be blank");
            }

            if (title.length() < 3 || title.length() > 255) {
                throw PostException.fromMessage("Title must be between 3 and 255 characters");
            }

            if (content == null || content.trim().isEmpty()) {
                throw PostException.fromMessage("Content cannot be blank");
            }

            if (author == null) {
                throw PostException.fromMessage("Post must have an author");
            }
        }
    }

    public static PostBuilder customBuilder() {
        return new PostBuilder();
    }

    public PostBuilder toBuilder() {
        return new PostBuilder()
                .id(this.id)
                .title(this.title)
                .content(this.content)
                .category(this.category)
                .author(this.author)
                .createdAt(this.createdAt)
                .tags(new HashSet<>(this.tags));
    }

//    end L1 builder

    //    usage L1 prototype
    //    usage L1 builder
    @Override
    public Post clone() {
        return Post.builder()
                .title(this.title)
                .content(this.content)
                .category(this.category)
                .author(this.author)
                .createdAt(LocalDateTime.now())
                .tags(new HashSet<>(this.tags))
                .build();
    }

}