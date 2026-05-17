package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.BugComment;
import com.example.repository.BugCommentRepository;
import com.example.service.BugCommentService;
import com.example.service.UserService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;

import java.util.List;

public class CommentsComponent extends VerticalLayout {

    private final BugCommentRepository commentRepository;
    private final UserService userService;
    private final BugCommentService commentService;
    private final VerticalLayout commentsList = new VerticalLayout();
    private TextArea commentInput;
    private Button addCommentButton;
    private Bug currentBug;

    public CommentsComponent(BugCommentRepository commentRepository, UserService userService) {
        this.commentRepository = commentRepository;
        this.userService = userService;
        this.commentService = new BugCommentService(commentRepository, userService);

        add(new Span("Comments"));

        commentsList.setSpacing(true);
        commentsList.setPadding(false);
        add(commentsList);

        commentInput = new TextArea("Add Comment");
        commentInput.setPlaceholder("Write your comment here...");
        commentInput.setMaxLength(1000);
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

        List<BugComment> comments = commentRepository.findByBug(currentBug);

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
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "4px")
                .set("padding", "12px")
                .set("background-color", "var(--lumo-contrast-5pct)");

        Paragraph author = new Paragraph(comment.getAuthor().getUsername());
        author.getStyle().set("font-weight", "bold").set("margin", "0");

        Span time = new Span(comment.getCreatedAt().toString());
        time.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "small");

        Paragraph text = new Paragraph(comment.getText());
        text.getStyle().set("margin", "8px 0 0 0");

        VerticalLayout layout = new VerticalLayout(author, time, text);
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.add(card);

        return layout;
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
