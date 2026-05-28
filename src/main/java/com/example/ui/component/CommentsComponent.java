package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.BugComment;
import com.example.presenter.BugPresenter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

import java.util.List;

@UIScope
@SpringComponent
public class CommentsComponent extends VerticalLayout {

    private final BugPresenter presenter;
    private final VerticalLayout commentsList = new VerticalLayout();
    private TextArea commentInput;
    private Button addCommentButton;
    private Bug currentBug;

    private boolean isExpanded = false;

    public CommentsComponent(BugPresenter presenter) {
        this.presenter = presenter;

        setHeight(null);
        setWidthFull();
        add(new Span("Comments"));

        commentsList.setSpacing(true);
        commentsList.setPadding(false);
        add(commentsList);

        commentInput = new TextArea("Add Comment");
        commentInput.setPlaceholder("Write your comment here...");
        commentInput.setWidthFull();
        commentInput.setHeight("80px");

        addCommentButton = new Button("Add Comment", e -> saveComment());

        VerticalLayout inputLayout = new VerticalLayout(commentInput, addCommentButton);
        inputLayout.setPadding(false);
        inputLayout.setSpacing(true);
        add(inputLayout);

        this.getElement().executeJs(
                "const style = document.createElement('style');" +
                        "style.innerHTML = ` " +
                        "  .comment-card .comment-actions { " +
                        "    opacity: 0; " +
                        "    transition: opacity 0.2s ease-in-out; " +
                        "    pointer-events: none; " +
                        "  } " +
                        "  .comment-card:hover { " +
                        "    background-color: var(--lumo-contrast-5pct) !important; " +
                        "  } " +
                        "  .comment-card:hover .comment-actions { " +
                        "    opacity: 1; " +
                        "    pointer-events: auto; " +
                        "  } " +
                        "  .small-action-btn { " +
                        "    width: 24px !important; " +
                        "    height: 24px !important; " +
                        "    min-width: 24px !important; " +
                        "    padding: 0 !important; " +
                        "    margin-left: 4px; " +
                        "  } " +
                        "`; " +
                        "document.head.appendChild(style);"
        );
    }

    public void setBug(Bug bug) {
        this.currentBug = bug;
        this.isExpanded = false;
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

        List<BugComment> comments = presenter.getCommentsByBug(currentBug);

        if (comments.isEmpty()) {
            commentsList.add(new Span("No comments yet"));
        } else {

            int limit = 5;
            boolean hasMore = comments.size() > limit;

            List<BugComment> displayList;
            if(hasMore && !isExpanded) {
                displayList = comments.subList(0,limit);
            }else{
                displayList=comments;
            }

            for (BugComment comment : displayList) {
                commentsList.add( createCommentCard(comment));
            }

            if(hasMore && !isExpanded) {
                Button showAllBtn = new Button("Show all ("+comments.size()+")", e -> {
                   isExpanded = true;
                   updateComments();
                });
                showAllBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                showAllBtn.setWidthFull();
                commentsList.add(showAllBtn);
            }

            else if(hasMore && isExpanded) {
                Button showLessBtn = new Button("Show less", e -> {
                    isExpanded = false;
                    updateComments();
                });
                showLessBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                showLessBtn.setWidthFull();
                commentsList.add(showLessBtn);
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
                .set("border-radius", "8px")
                .set("padding", "8px 12px")
                .set("background-color", "var(--lumo-base-color)");

        Paragraph author = new Paragraph(comment.getAuthor().getUsername());
        author.getStyle().set("font-weight", "600").set("margin", "0").set("font-size", "var(--lumo-font-size-s)");

        Span time = new Span(comment.getCreatedAt().toString());
        time.getStyle().set("font-size", "var(--lumo-font-size-xxs)").set("color", "var(--lumo-secondary-text-color)");

        Paragraph textDisplay = new Paragraph(comment.getText());
        textDisplay.getStyle().set("margin", "4px 0 0 0").set("font-size", "var(--lumo-font-size-m)");

        VerticalLayout editLayout = new VerticalLayout();
        editLayout.setPadding(false);
        editLayout.setSpacing(true);
        editLayout.setVisible(false);

        TextArea editArea = new TextArea();
        editArea.setWidthFull();
        editArea.setValue(comment.getText());

        Button saveBtn = new Button("Save", e -> {
            presenter.updateComment(comment, editArea.getValue());
            updateComments();
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);

        Button cancelBtn = new Button("Cancel", e -> {
            editLayout.setVisible(false);
            textDisplay.setVisible(true);
        });
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        editLayout.add(editArea, new HorizontalLayout(saveBtn, cancelBtn));

        HorizontalLayout actions = new HorizontalLayout();
        actions.addClassName("comment-actions");
        actions.setSpacing(false);
        actions.getStyle()
                .set("position", "absolute")
                .set("top", "8px")
                .set("right", "8px");

        if (presenter.canEditComment(comment)) {
            Icon editIcon = VaadinIcon.EDIT.create();
            editIcon.setSize("14px");

            Button editBtn = new Button(editIcon);
            editBtn.addClassName("small-action-btn");
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            editBtn.getStyle().set("color", "#2980b9");

            editBtn.addClickListener(e -> {
                textDisplay.setVisible(false);
                editLayout.setVisible(true);
                editArea.focus();
            });
            actions.add(editBtn);
        }

        if (presenter.canDeleteComment(comment)) {
            Icon deleteIcon = VaadinIcon.TRASH.create();
            deleteIcon.setSize("14px");

            Button deleteBtn = new Button(deleteIcon);
            deleteBtn.addClassName("small-action-btn");
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            deleteBtn.getStyle().set("color", "#e74c3c");

            deleteBtn.addClickListener(e -> {
                presenter.deleteComment(comment);
                updateComments();
            });
            actions.add(deleteBtn);
        }

        VerticalLayout body = new VerticalLayout(author, time, textDisplay, editLayout);
        body.setPadding(false);
        body.setSpacing(false);

        card.add(body, actions);
        return card;
    }

    private void saveComment() {
        if (currentBug == null || currentBug.getId() == null) {
            return;
        }

        String text = commentInput.getValue();
        if (text.isEmpty()) {
            return;
        }

        presenter.addComment(currentBug, text);
        isExpanded = true;
        updateComments();
        commentInput.clear();
    }
}
