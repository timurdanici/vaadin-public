package com.example.ui.view;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.presenter.BugPresenter;
import com.example.repository.BugCommentRepository;
import com.example.service.UserService;
import com.example.ui.component.BugForm;
import com.example.ui.component.CommentsComponent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;


@Route(value = "", layout = MainLayout.class)
@PermitAll
@PageTitle("Bug List")
public class BugListView extends VerticalLayout {

    private final Grid<Bug> grid = new Grid<>(Bug.class);

    private final BugForm form;
    private final CommentsComponent comments;

    private final BugPresenter presenter;

    private ComboBox<BugStatus> filterStatus = new ComboBox<>("Filter by Status");
    private Button newBugButton = new Button("New Bug");
    private List<Bug> allBugs = List.of();

    public BugListView(BugPresenter presenter, BugCommentRepository commentRepository, UserService userService) {
        addClassName("bug-list-view");
        setSizeFull();
        this.presenter = presenter;
        presenter.setView(this);

        form = new BugForm(presenter, userService);
        comments = new CommentsComponent(commentRepository, userService);

        presenter.initForm(form);
        grid.setColumns("title", "severity", "status");
        grid.setSizeFull();
        grid.asSingleSelect().addValueChangeListener(e -> {
            form.setBug(e.getValue());
            comments.setBug(e.getValue());
        });

        grid.addComponentColumn(this::createProgressBar)
                .setHeader("Progress");

        grid.addColumn(bug -> bug.getAssignee() != null ? bug.getAssignee().getUsername() : "-")
                .setHeader("Assignee");

        configureFilters();

        HorizontalLayout toolbar = new HorizontalLayout(filterStatus);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.CENTER);

        VerticalLayout formAndComments = new VerticalLayout(form, comments);
        formAndComments.setPadding(false);


        SplitLayout split = new SplitLayout(grid, formAndComments);
        split.setSplitterPosition(70);
        split.setSizeFull();
        add(toolbar, split);
        expand(split);
        presenter.loadBugs();

    }

    private void configureFilters() {
        filterStatus.setItems(BugStatus.values());
        filterStatus.addValueChangeListener(e -> applyFilters());
        filterStatus.setClearButtonVisible(true);
    }

    private void applyFilters() {
        List<Bug> filtered = allBugs;

        if (filterStatus.getValue() != null) {
            BugStatus selectedStatus = filterStatus.getValue();
            filtered = filtered.stream()
                    .filter(bug -> bug.getStatus() == selectedStatus)
                    .toList();
        }

        grid.setItems(filtered);
    }

    private ProgressBar createProgressBar(Bug bug) {
        ProgressBar bar = new ProgressBar();

        double progress =
                Math.max(0,
                        Math.min(100, bug.getProgressPercentage())) / 100.0;

        bar.setValue(progress);

        return bar;
    }


    public void showBugs(List<Bug> bugs) {
        this.allBugs = bugs;
        applyFilters();
    }

    public void clearForm() {
        form.setBug(null);
        comments.setBug(null);
        grid.deselectAll();
    }

    public void setupNewBugAction(Runnable action) {
        newBugButton.addClickListener(e -> {
            action.run();
            clearForm();
        });
    }
}
