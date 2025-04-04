package tomasz.test.mediator;

import tomasz.test.models.Like;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentReply;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

// start L4 mediator - mediator interface
public interface NotificationMediator {
    void notifyCommentAdded(Post post, Comment comment, User commenter);

    void notifyPostLiked(Post post, Like like, User liker);

    void notifyCommentReplied(Comment parentComment, CommentReply reply, User replier, Post post);
}
