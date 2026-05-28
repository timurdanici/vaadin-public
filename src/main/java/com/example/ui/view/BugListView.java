package com.example.ui.view;

import com.example.model.Bug;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.presenter.BugPresenter;
import com.example.ui.component.BugForm;
import com.example.ui.component.CommentsComponent;
import com.example.ui.component.TasksComponent;
import com.example.ui.component.AttachmentsComponent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import java.util.List;
import java.util.Collections;


@Route(value = "", layout = MainLayout.class)
@PermitAll
@PageTitle("Bug List")
public class BugListView extends VerticalLayout {


    private final Grid<Bug> grid = new Grid<>(Bug.class);

    private final BugForm form;
    private final CommentsComponent comments;
    private final TasksComponent tasksComponent;
    private final AttachmentsComponent attachments;

    private final BugPresenter presenter;

    private ComboBox<BugStatus> filterStatus = new ComboBox<>("Filter by Status");
    private ComboBox<Team> filterTeam = new ComboBox<>("Filter by Team");
    private Button newBugButton = new Button("New Bug");
    private List<Bug> allBugs = List.of();
    private User currentUser;

    private Button toggleDetailsButton = new Button(new Icon(VaadinIcon.ARROW_LEFT));

    private boolean detailsVisible = false;
    SplitLayout split;

    private int currentPage = 0;
    private int pageSize = 20;

    private Button prevPageButton = new Button("Prev");
    private Button nextPageButton = new Button("Next");
    private Span pageInfo = new Span();

    private final Hr divider1 = new Hr();
    private final Hr divider2 = new Hr();
    private final Hr divider3 = new Hr();

    public BugListView(BugPresenter presenter, CommentsComponent comments, TasksComponent tasksComponent, AttachmentsComponent attachments) {
        addClassName("bug-list-view");
        setSizeFull();
        this.presenter = presenter;
        presenter.setView(this);

        form = new BugForm(presenter);
        this.comments = comments;
        this.tasksComponent = tasksComponent;
        this.attachments = attachments;

        presenter.initForm(form);
        grid.setColumns("title", "status");
        grid.setSizeFull();

        grid.addComponentColumn(this::createSeverityBadge)
                .setHeader("Severity")
                .setAutoWidth(true);

        grid.addComponentColumn(this::createProgressBar)
                .setHeader("Progress");

        grid.addColumn(bug -> bug.getAssignee() != null ? bug.getAssignee().getUsername() : "Not assigned")
                .setHeader("Assignee");

        grid.asSingleSelect().addValueChangeListener(e -> {
            Bug selected = e.getValue();

            form.setBug(selected);
            comments.setBug(selected);
            tasksComponent.setBug(selected, currentUser);
            attachments.setBug(selected);

            if (selected != null) {
                tasksComponent.setOnProgressChange(() -> grid.getDataProvider().refreshItem(selected));
                showDetails();
                updateSubComponentVisibility(selected);
            } else {
                hideDetails();
            }
        });

        configureFilters();

        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        Span spacer = new Span();
        toolbar.setFlexGrow(1, spacer);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        toolbar.add(filterStatus, filterTeam, spacer, prevPageButton, pageInfo, nextPageButton, toggleDetailsButton);

        prevPageButton.addClickListener(e -> {
            if (currentPage > 0) {
                currentPage--;
                applyFilters();
            }
        });

        nextPageButton.addClickListener(e -> {
            currentPage++;
            applyFilters();
        });

        toggleDetailsButton.addClickListener(e -> {
            if (detailsVisible) {
                grid.deselectAll();
                hideDetails();
            } else {
                showDetails();
                updateSubComponentVisibility(new Bug());
            }
        });


        divider1.getStyle().set("margin", "var(--lumo-space-s) 0");
        divider2.getStyle().set("margin", "var(--lumo-space-s) 0");
        divider3.getStyle().set("margin", "var(--lumo-space-s) 0");

        VerticalLayout formAndComments = new VerticalLayout(form, divider1, tasksComponent, divider2, attachments, divider3, comments);
        formAndComments.setPadding(false);
        formAndComments.setSpacing(true);
        formAndComments.setHeightFull();

        formAndComments.getStyle().set("overflow-y", "auto");
        formAndComments.getStyle().set("display", "block");


        form.setHeight(null);
        tasksComponent.setHeight(null);
        attachments.setHeight(null);
        comments.setHeight(null);

        split = new SplitLayout(grid, formAndComments);
        split.setSplitterPosition(100);
        split.setSizeFull();
        add(toolbar, split);
        expand(split);
        presenter.loadBugs();

    }

    private void configureFilters() {
        filterStatus.setItems(BugStatus.values());
        filterStatus.addValueChangeListener(e -> applyFilters());
        filterStatus.setClearButtonVisible(true);

        filterTeam.setItemLabelGenerator(Team::getName);
        filterTeam.addValueChangeListener(e -> applyFilters());
        filterTeam.setClearButtonVisible(true);
        filterTeam.setVisible(false);
    }

    public void showTeamFeatures(List<Team> teams) {

        filterTeam.setVisible(true);
        filterTeam.setItems(teams);

        grid.addColumn(bug ->
                        bug.getTeam() != null
                                ? bug.getTeam().getName()
                                : "No Team")
                .setHeader("Team");
    }

    private void applyFilters() {

        List<Bug> filtered = allBugs;

        if (filterStatus.getValue() != null) {
            BugStatus selectedStatus = filterStatus.getValue();
            filtered = filtered.stream()
                    .filter(bug -> bug.getStatus() == selectedStatus)
                    .toList();
        }

        if (filterTeam.getValue() != null) {
            Team selectedTeam = filterTeam.getValue();
            filtered = filtered.stream()
                    .filter(bug -> bug.getTeam() != null
                            && bug.getTeam().getId().equals(selectedTeam.getId()))
                    .toList();
        }

        int total = filtered.size();
        int pageCount = Math.max(1, (int) Math.ceil((double) total / pageSize));

        if (currentPage > pageCount - 1) {
            currentPage = pageCount - 1;
        }
        if (currentPage < 0) {
            currentPage = 0;
        }

        int fromIndex = Math.min(currentPage * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<Bug> pageItems = fromIndex < toIndex ? filtered.subList(fromIndex, toIndex) : Collections.emptyList();
        grid.setItems(pageItems);

        prevPageButton.setEnabled(currentPage > 0);
        nextPageButton.setEnabled(currentPage < pageCount - 1);
        pageInfo.setText((currentPage + 1) + " / " + pageCount);
    }

    private void showDetails() {
        if(!detailsVisible) {
            detailsVisible = true;
            split.setSplitterPosition(57);
            toggleDetailsButton.setIcon(new Icon(VaadinIcon.ARROW_RIGHT));
        }

    }

    private void hideDetails() {
        if (detailsVisible) {
            detailsVisible = false;
            split.setSplitterPosition(100);
            toggleDetailsButton.setIcon(new Icon(VaadinIcon.ARROW_LEFT));
        }
    }

    private void updateSubComponentVisibility(Bug bug){
        boolean isExistingBug = bug != null && bug.getId() != null;

        tasksComponent.setVisible(isExistingBug);
        comments.setVisible(isExistingBug);
        attachments.setVisible(isExistingBug);

        divider1.setVisible(isExistingBug);
        divider2.setVisible(isExistingBug);
        divider3.setVisible(isExistingBug);
    }

    private ProgressBar createProgressBar(Bug bug) {
        ProgressBar bar = new ProgressBar();

        double taskProgress = presenter.getTaskProgress(bug.getId());
        double progress = taskProgress / 100.0;

        bar.setValue(progress);

        return bar;
    }

    private Span createSeverityBadge(Bug bug) {

        Span badge = new Span(bug.getSeverity().name());

        badge.getStyle()
                .set("color", "white")
                .set("padding", "4px 10px")
                .set("border-radius", "12px")
                .set("font-size", "12px")
                .set("font-weight", "600");

        switch (bug.getSeverity()) {

            case LOW -> badge.getStyle().set("background-color", "#2ecc71");

            case MEDIUM -> badge.getStyle().set("background-color", "#f39c12");

            case HIGH -> badge.getStyle().set("background-color", "#e67e22");

            case CRITICAL -> badge.getStyle().set("background-color", "#e74c3c");
        }

        return badge;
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

    public void showError(String message){
        form.createErrorNotification(message).open();
    }

    public void setupNewBugAction(Runnable action) {
        newBugButton.addClickListener(e -> {
            action.run();
            clearForm();
        });
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
}