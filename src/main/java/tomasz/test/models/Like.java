package tomasz.test.models;

import jakarta.persistence.*;
import lombok.*;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

@Entity
@Table(name = "post_likes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Like {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private boolean isLike; // true for like, false for dislike

    //  start L1 builder
    public static class LikeBuilder {
        private Long id;
        private Post post;
        private User user;
        private boolean isLike;

        public LikeBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public LikeBuilder post(Post post) {
            this.post = post;
            return this;
        }

        public LikeBuilder user(User user) {
            this.user = user;
            return this;
        }

        public LikeBuilder isLike(boolean isLike) {
            this.isLike = isLike;
            return this;
        }

        public Like build() {
            Like like = new Like();
            like.setId(id);
            like.setPost(post);
            like.setUser(user);
            like.setLike(isLike);
            return like;
        }
    }

    public static LikeBuilder customLikeBuilder() {
        return new LikeBuilder();
    }

    public LikeBuilder toBuilder() {
        return new LikeBuilder()
                .id(this.id)
                .post(this.post)
                .user(this.user)
                .isLike(this.isLike);
    }
//  end L1 builder
}
