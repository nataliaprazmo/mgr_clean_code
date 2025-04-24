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
    private static final String EDIT_MARKER_REPLY = " ✏ (edited reply)";
    private static final String EDIT_MARKER_COMMENT = " ✏ (edited comment)";

    @Override
    public void visit(Comment comment) {
        editCommentContent(comment, EDIT_MARKER_COMMENT);
    }

    @Override
    public void visit(CommentReply reply) {
        editCommentContent(reply, EDIT_MARKER_REPLY);
    }

//    private void editCommentContent(CommentComponent commentBase) {
//        if (editDTO.getContent() == null || editDTO.getContent().isBlank()) {
//            return;
//        }
//
//        String content = editDTO.getContent();
//        String editMarker = commentBase instanceof CommentReply ?
//                " ✏ (edited reply)" : " ✏ (edited comment)";
//
//        content = content.replace(editMarker, "");
//
//        commentBase.setContent(content + editMarker);
//        commentBase.setEditedAt(LocalDateTime.now());
//        commentBase.setEdited(true);
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    private void editCommentContent(CommentComponent commentBase, String editMarker) {
        validateEditContent();
        String cleanedContent = removeExistingEditMarker(editDTO.getContent());
//        updateCommentWithEditedContent(commentBase, cleanedContent, editMarker, LocalDateTime.now());
        updateCommentWithEditedContent(commentBase, cleanedContent, editMarker);
    }

    // T9 jedna rola funkcji
    private void validateEditContent() {
        if (editDTO == null) {
            throw new IllegalStateException("Edit data cannot be null");
        }

        if (editDTO.getContent() == null || editDTO.getContent().isBlank()) {
            return;
        }
    }

    // T9 jedna rola funkcji
    private String removeExistingEditMarker(String content) {
        String result = content;
        result = result.replace(EDIT_MARKER_REPLY, "");
        result = result.replace(EDIT_MARKER_COMMENT, "");
        return result;
    }

    // T9 jedna rola funkcji
    // T9 max 3 argumenty
//    private void updateCommentWithEditedContent(CommentComponent comment, String content, String editMarker, LocalDateTime editTime) {
    private void updateCommentWithEditedContent(CommentComponent comment, String content, String editMarker) {
        if (content == null || content.isBlank()) {
            return;
        }

        comment.setContent(content + editMarker);
//        comment.setEditedAt(editTime);
        comment.setEditedAt(LocalDateTime.now());
        comment.setEdited(true);
    }
}