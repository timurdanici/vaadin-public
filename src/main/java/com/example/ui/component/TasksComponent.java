package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.Task;
import com.example.model.User;
import com.example.presenter.BugPresenter;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

import java.util.List;

@UIScope
@SpringComponent
public class TasksComponent extends VerticalLayout {

    private final BugPresenter presenter;
    private Bug currentBug;
    private User currentUser;

    private Details detailsSection;
    private Grid<Task> tasksGrid;
    private Span progressSpan;
    private Runnable onProgressChange;

    public TasksComponent(BugPresenter presenter) {
        this.presenter = presenter;
        this.onProgressChange = () -> {};

        addClassName("tasks-component");
        setPadding(true);
        setSpacing(true);

        progressSpan = new Span();
        progressSpan.getStyle().set("font-weight", "600");

        tasksGrid = new Grid<>(Task.class, false);
        tasksGrid.setHeight("200px");
        tasksGrid.setAllRowsVisible(false);
        tasksGrid.addClassName("tasks-grid");

        tasksGrid.setMinWidth("100%");

        tasksGrid.addColumn(Task::getTitle)
                .setHeader("Task Title")
                .setFlexGrow(1);

        tasksGrid.addColumn(task ->
            task.getBug().getAssignee() != null ? task.getBug().getAssignee().getUsername() : "Unassigned"
        )
                .setHeader("Assigned To")
                .setWidth("120px");

        tasksGrid.addComponentColumn(this::createCompletionToggle)
                .setHeader("Status")
                .setWidth("100px")
                .setFlexGrow(0);

        tasksGrid.addComponentColumn(this::createDeleteButton)
                .setHeader("Delete")
                .setWidth("80px")
                .setFlexGrow(0);

        TextField newTaskField = new TextField("New Task");
        newTaskField.setPlaceholder("Enter task title...");
        newTaskField.setWidthFull();

        Button addTaskButton = new Button("Add Task");
        addTaskButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        addTaskButton.addClickListener(e -> {
            String title = newTaskField.getValue().trim();
            if (!title.isEmpty() && currentBug != null) {
                Task task = presenter.createTask(title, currentBug, currentUser);
                presenter.updateTask(task);

                refreshTasks();
                newTaskField.clear();
            }
        });

        HorizontalLayout addTaskLayout = new HorizontalLayout(newTaskField, addTaskButton);
        addTaskLayout.setWidthFull();
        addTaskLayout.setAlignItems(Alignment.END);

        VerticalLayout taskFormLayout = new VerticalLayout(addTaskLayout, tasksGrid);
        taskFormLayout.setWidthFull();
        taskFormLayout.setPadding(false);
        taskFormLayout.setSpacing(true);

        detailsSection = new Details("Tasks (" + 0 + ")", taskFormLayout);
        detailsSection.setOpened(true);
        detailsSection.setWidthFull();

        setHeight(null);
        setPadding(false);
        add(progressSpan, detailsSection);
    }

    private com.vaadin.flow.component.Component createCompletionToggle(Task task) {
        Checkbox checkbox = new Checkbox();
        checkbox.setValue(task.getCompleted());
        checkbox.setEnabled(canModifyTask(task));

        checkbox.addValueChangeListener(e -> {
            if (!e.isFromClient()) {
                return;
            }

            presenter.changeTaskStatus(task.getId(), e.getValue());
            refreshTasks();
            onProgressChange.run();
        });

        return checkbox;
    }

    private com.vaadin.flow.component.Component createDeleteButton(Task task) {
        Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            presenter.deleteTask(task.getId());
            refreshTasks();
            onProgressChange.run();
        });
        deleteBtn.setEnabled(canModifyTask(task));
        return deleteBtn;
    }


    private boolean canModifyTask(Task task) {
        if (currentUser == null) return false;
        return presenter.isManager() || presenter.isTeamLead() ||
                (task.getBug().getAssignee() != null && task.getBug().getAssignee().getId().equals(currentUser.getId()));
    }

    public void setBug(Bug bug, User user) {
        this.currentBug = bug;
        this.currentUser = user;
        refreshTasks();
    }

    public void setOnProgressChange(Runnable callback) {
        this.onProgressChange = callback;
    }

    private void refreshTasks() {
        if (currentBug == null) {
            tasksGrid.setItems(List.of());
            progressSpan.setText("No bug selected");
            detailsSection.setSummaryText("Tasks (0)");
            return;
        }

        List<Task> tasks = presenter.getTasksForBug(currentBug.getId());
        tasksGrid.setItems(tasks);

        int total = tasks.size();
        int completed = (int) tasks.stream().filter(Task::getCompleted).count();

        progressSpan.setText(String.format("Tasks Progress: %d/%d completed", completed, total));
        if (total > 0) {
            double percentage = (completed * 100.0) / total;
            progressSpan.getStyle().set("color", percentage >= 100 ? "green" : "orange");
        }

        detailsSection.setSummaryText("Tasks (" + total + ")");
        onProgressChange.run();
    }
}

