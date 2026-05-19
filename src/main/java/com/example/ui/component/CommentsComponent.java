package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.BugComment;
import com.example.repository.BugCommentRepository;
import com.example.service.BugCommentService;
import com.example.service.CommentPermissionService;
import com.example.service.UserService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;

import java.util.List;

public class CommentsComponent extends VerticalLayout {

    private final BugCommentRepository commentRepository;
    private final UserService userService;
    private final BugCommentService commentService;
    private final CommentPermissionService permissionService;
    private final VerticalLayout commentsList = new VerticalLayout();
    private TextArea commentInput;
    private Button addCommentButton;
    private Bug currentBug;

    public CommentsComponent(BugCommentRepository commentRepository, UserService userService, CommentPermissionService permissionService) {
        this.commentRepository = commentRepository;
        this.userService = userService;
        this.permissionService = permissionService;
        this.commentService = new BugCommentService(commentRepository, userService);
        setWidthFull();
        add(new Span("Comments"));

        commentsList.setSpacing(true);
        commentsList.setPadding(false);
        add(commentsList);

        commentInput = new TextArea("Add Comment");
        commentInput.setPlaceholder("Write your comment here...");
//        commentInput.setMaxLength(1500);
        commentInput.setWidthFull();
        commentInput.setHeight("80px");

        addCommentButton = new Button("Add Comment", e -> saveComment());

        VerticalLayout inputLayout = new VerticalLayout(commentInput, addCommentButton);
        inputLayout.setPadding(false);
        inputLayout.setSpacing(true);
        add(inputLayout);
    }

    public void setBug(Bug bug) {
        this.currentBug = bug;
        updateComments();
        commentInput.clear();

        if (bug == null || bug.getId() == null) {
            setVisible(false);
        } else {
            setVisible(true);
        }
    }


    private void updateComments() {
        commentsList.removeAll();

        if (currentBug == null || currentBug.getId() == null) {
            return;
        }

        List<BugComment> comments = commentRepository.findByBugWithAuthor(currentBug);

        if (comments.isEmpty()) {
            commentsList.add(new Span("No comments yet"));
        } else {
            for (BugComment comment : comments) {
                commentsList.add(createCommentCard(comment));
            }
        }
    }

    private Component createCommentCard(BugComment comment) {

        Div card = new Div();
        card.setWidthFull();
        card.addClassName("comment-card");

        card.getStyle()
                .set("position", "relative")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "6px")
                .set("padding", "12px")
                .set("background-color", "var(--lumo-contrast-5pct)");

        Paragraph author = new Paragraph(comment.getAuthor().getUsername());
        author.getStyle()
                .set("font-weight", "600")
                .set("margin", "0");

        Span time = new Span(comment.getCreatedAt().toString());
        time.getStyle()
                .set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        Paragraph text = new Paragraph(comment.getText());
        text.getStyle().set("margin", "8px 0 0 0");

        VerticalLayout content = new VerticalLayout(author, time, text);
        content.setPadding(false);
        content.setSpacing(false);


        HorizontalLayout actions = new HorizontalLayout();
        actions.addClassName("comment-actions");

        actions.setSpacing(false);
        actions.setPadding(false);

        actions.getStyle()
                .set("position", "absolute")
                .set("right", "8px")
                .set("top", "8px")
                .set("align-items", "center");

        if (permissionService.canEdit(comment)) {

            Icon edit = VaadinIcon.EDIT.create();
            edit.setSize("16px");

            edit.getStyle()
                    .set("cursor", "pointer")
                    .set("color", "var(--lumo-primary-text-color)");

            edit.addClickListener(e -> openEditDialog(comment));

            actions.add(edit);
        }

        if (permissionService.canDelete(comment)) {

            Icon delete = VaadinIcon.TRASH.create();
            delete.setSize("16px");

            delete.getStyle()
                    .set("cursor", "pointer")
                    .set("color", "var(--lumo-error-text-color)");

            delete.addClickListener(e -> {
                commentService.deleteComment(comment);
                updateComments();
            });

            actions.add(delete);
        }

        card.add(content, actions);

        return card;
    }

    private void openEditDialog(BugComment comment) {

        Dialog dialog = new Dialog();

        TextArea editArea = new TextArea();
        editArea.setValue(comment.getText());
        editArea.setWidthFull();

        Button save = new Button("Save", e -> {
            commentService.updateComment(comment, editArea.getValue());
            updateComments();
            dialog.close();
        });

        Button cancel = new Button("Cancel", e -> dialog.close());

        dialog.add(editArea, new HorizontalLayout(save, cancel));
        dialog.open();
    }


    private void saveComment() {
        if (currentBug == null || currentBug.getId() == null) {
            return;
        }

        String text = commentInput.getValue();
        if (text.isEmpty()) {
            return;
        }

        commentService.addComment(currentBug, text);
        updateComments();
        commentInput.clear();
    }
}
