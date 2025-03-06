package tomasz.test.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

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
}