package tomasz.test.visitor;

import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.comment.CommentReply;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// start L5 visitor
public class DisplayVisitor implements CommentVisitor {
    private final StringBuilder htmlBuilder = new StringBuilder();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    // Eliminacja magicznych ciągów znaków
    private static final String COMMENT_ICON = "💬";
    private static final String REPLY_ICON = "↪";
    private static final String EDIT_ICON = "✏️";
    private static final String COMMENT_CSS_CLASS = "comment-history-item";
    private static final String REPLY_CSS_CLASS = "reply-history-item ms-3";
    private static final String COMMENT_ACTION = "commented";
    private static final String REPLY_ACTION = "replied";

    @Override
    public void visit(Comment comment) {
//        buildCommentHtml(comment, COMMENT_CSS_CLASS, COMMENT_ICON, COMMENT_ACTION);
        buildCommentHtml(comment, false);
    }

    @Override
    public void visit(CommentReply reply) {
//        buildCommentHtml(reply, REPLY_CSS_CLASS, REPLY_ICON, REPLY_ACTION);
        buildCommentHtml(reply, true);
    }

    public String getHtmlOutput() {
        return htmlBuilder.toString();
    }

//    private void buildCommentHtml(CommentComponent comment, String cssClass, String icon, String action) {
//        String editedIcon = comment.isEdited() ? "✏️" + icon : icon;
//        String editInfo = getEditInfo(comment);
//
//        htmlBuilder.append("<div class='").append(cssClass).append(" mb-2'>")
//                .append(editedIcon)
//                .append("<strong>").append(comment.getAuthor().getUsername()).append("</strong>")
//                .append(" ").append(action).append(" on ")
//                .append("<span class='text-muted'>").append(comment.getCreatedAt().format(DATE_FORMAT)).append("</span>")
//                .append("<span class='text-muted'>").append(editInfo).append("</span>")
//                .append("</div>");
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    // T9 max 3 argumenty
//    private void buildCommentHtml(CommentComponent comment, String cssClass, String icon, String action) {
    private void buildCommentHtml(CommentComponent comment, boolean isReply) {
        // Wyrzucamy wyjątek, jeśli komentarz jest null
        if (comment == null) {
            throw new IllegalArgumentException("Comment cannot be null");
        }
        String icon = isReply ? REPLY_ICON : COMMENT_ICON;
        String cssClass = isReply ? REPLY_CSS_CLASS : COMMENT_CSS_CLASS;
        String action = isReply ? REPLY_ACTION : COMMENT_ACTION;

        String displayIcon = createDisplayIcon(comment, icon);
        String editInfo = createEditInfo(comment);
        appendCommentHtml(comment, cssClass, displayIcon, action, editInfo);
    }

    // T9 jedna rola funkcji
    private String createDisplayIcon(CommentComponent comment, String icon) {
        return comment.isEdited() ? EDIT_ICON + icon : icon;
    }

    // T9 jedna rola funkcji
    private String createEditInfo(CommentComponent comment) {
        return comment.isEdited()
                ? " (edited " + EDIT_ICON + " " + formatDateTime(comment.getEditedAt()) + ")"
                : "";
    }

    // T9 jedna rola funkcji
    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_FORMAT);
    }

    // T9 jedna rola funkcji
    private void appendCommentHtml(CommentComponent comment, String cssClass,
                                   String icon, String action, String editInfo) {
        htmlBuilder.append("<div class=\"").append(cssClass).append("\">")
                .append(icon)
                .append("<strong>").append(comment.getAuthor().getUsername()).append("</strong>")
                .append(" ").append(action).append(" on ")
                .append("<span>").append(formatDateTime(comment.getCreatedAt())).append("</span>")
                .append("<span>").append(editInfo).append("</span>")
                .append("<p>").append(comment.getContent()).append("</p>")
                .append("</div>");
    }
}