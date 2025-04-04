package tomasz.test.visitor;

import lombok.RequiredArgsConstructor;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.comment.CommentEditDTO;
import tomasz.test.models.comment.CommentReply;

import java.time.LocalDateTime;

// start L5 visitor
@RequiredArgsConstructor
public class EditVisitor implements CommentVisitor {
    private final CommentEditDTO editDTO;

    @Override
    public void visit(Comment comment) {
        editCommentContent(comment);
    }

    @Override
    public void visit(CommentReply reply) {
        editCommentContent(reply);
    }

    private void editCommentContent(CommentComponent commentBase) {
        if (editDTO.getContent() == null || editDTO.getContent().isBlank()) {
            return;
        }

        String content = editDTO.getContent();
        String editMarker = commentBase instanceof CommentReply ?
                " ✏ (edited reply)" : " ✏ (edited comment)";

        content = content.replace(editMarker, "");

        commentBase.setContent(content + editMarker);
        commentBase.setEditedAt(LocalDateTime.now());
        commentBase.setEdited(true);
    }
}