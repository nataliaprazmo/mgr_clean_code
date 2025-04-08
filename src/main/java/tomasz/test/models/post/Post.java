package tomasz.test.models.post;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.category.Category;
import tomasz.test.models.Like;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.user.User;
import tomasz.test.state.*;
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
// public class Post {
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

    // usage L2 composite tags
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "post_tags", joinColumns = @JoinColumn(name = "post_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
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

    // usage L5 state
    @Enumerated(EnumType.STRING)
    private PostStatus status;

    @Transient // This field won't be persisted
    private PostState state;

    @PostLoad // This method will be called after loading from DB
    private void initState() {
        this.state = createStateFromStatus();
    }

    private PostState createStateFromStatus() {
        if (status == null) {
            return new DraftPostState();
        }
        return switch (status) {
            case PUBLISHED -> new PublishedPostState();
            case ARCHIVED -> new ArchivedPostState();
            default -> new DraftPostState();
        };
    }

    public Post publish(User user) {
        Post result = state.publish(this, user);
        this.state = new PublishedPostState();
        this.status = PostStatus.PUBLISHED;
        return result;
    }

    public Post archive(User user) {
        Post result = state.archive(this, user);
        this.state = new ArchivedPostState();
        this.status = PostStatus.ARCHIVED;
        return result;
    }

    public Post draft(User user) {
        Post result = state.draft(this, user);
        this.state = new DraftPostState();
        this.status = PostStatus.DRAFT;
        return result;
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
        // usage L2 composite tag
        private Set<Tag> tags = new HashSet<>();
        // usage L5 state
        private PostStatus status;

        public PostBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PostBuilder status(PostStatus status) {
            this.status = status;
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
                post.setId(id); // set the ID if it exists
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

            if (status != null) {
                post.setStatus(status);
                post.setState(post.createStateFromStatus());
            } else {
                post.setState(new DraftPostState());
                post.setStatus(PostStatus.DRAFT);
            }

            return post;
        }

        public Post buildDraft() {
            if (status == null) {
                status = PostStatus.DRAFT;
            }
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

    // end L1 builder

    // usage L1 prototype
    // usage L1 builder
    @Override
    public Post clone() {
        return Post.builder()
                .title(this.title)
                .content(this.content)
                .category(this.category)
                .author(this.author)
                .createdAt(LocalDateTime.now())
                .tags(new HashSet<>(this.tags))
                .status(this.status)
                .build();
    }

}