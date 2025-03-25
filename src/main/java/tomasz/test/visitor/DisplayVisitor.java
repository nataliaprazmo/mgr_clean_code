package tomasz.test.visitor;

import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.comments.CommentReply;

import java.time.format.DateTimeFormatter;

// start L5 visitor
public class DisplayVisitor implements CommentVisitor {
    private final StringBuilder htmlBuilder = new StringBuilder();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    @Override
    public void visit(Comment comment) {
        buildCommentHtml(comment, "comment-history-item", "💬", "commented");
    }

    @Override
    public void visit(CommentReply reply) {
        buildCommentHtml(reply, "reply-history-item ms-3", "↪", "replied");
    }

    public String getHtmlOutput() {
        return htmlBuilder.toString();
    }

    private void buildCommentHtml(CommentComponent comment, String cssClass, String icon, String action) {
        String editedIcon = comment.isEdited() ? "✏️" + icon : icon;
        String editInfo = getEditInfo(comment);

        htmlBuilder.append("<div class='").append(cssClass).append(" mb-2'>")
                .append(editedIcon)
                .append("<strong>").append(comment.getAuthor().getUsername()).append("</strong>")
                .append(" ").append(action).append(" on ")
                .append("<span class='text-muted'>").append(comment.getCreatedAt().format(DATE_FORMAT)).append("</span>")
                .append("<span class='text-muted'>").append(editInfo).append("</span>")
                .append("</div>");
    }

    private String getEditInfo(CommentComponent comment) {
        return comment.isEdited()
                ? " <small class='text-muted'>(edited ✏️ " + comment.getEditedAt().format(DATE_FORMAT) + ")</small>"
                : "";
    }
}