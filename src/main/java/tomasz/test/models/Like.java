package tomasz.test.models;

import jakarta.persistence.*;
import lombok.*;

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
        private Post post;
        private User user;
        private boolean isLike;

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
                .post(this.post)
                .user(this.user)
                .isLike(this.isLike);
    }
//  end L1 builder
}
