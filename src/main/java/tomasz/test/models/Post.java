package tomasz.test.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import tomasz.test.exceptions.PostException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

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

    // start L1 builder
    public static class PostBuilder {
        private String title;
        private String content;
        private Category category;
        private User author;
        private Set<Like> likes = new HashSet<>();

        public PostBuilder title(String title) {
            this.title = title;
            return this;
        }

        public PostBuilder content(String content) {
            this.content = content;
            return this;
        }

        public PostBuilder category(Category category) {
            this.category = category;
            return this;
        }

        public PostBuilder author(User author) {
            this.author = author;
            return this;
        }

        public PostBuilder addLike(Like like) {
            this.likes.add(like);
            return this;
        }

        public Post build() {
            validate();

            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setCategory(category);
            post.setAuthor(author);
            post.setLikes(likes);
            post.setCreatedAt(LocalDateTime.now());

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
                .title(this.title)
                .content(this.content)
                .category(this.category)
                .author(this.author);
    }

//    end L1 builder
}