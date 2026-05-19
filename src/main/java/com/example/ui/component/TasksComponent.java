package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.Task;
import com.example.model.User;
import com.example.service.TaskService;
import com.example.service.UserService;
import com.example.service.CommentPermissionService;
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

import java.util.List;

public class TasksComponent extends VerticalLayout {

    private final TaskService taskService;
    private final UserService userService;
    private final CommentPermissionService permissionService;
    private Bug currentBug;
    private User currentUser;

    private Details detailsSection;
    private Grid<Task> tasksGrid;
    private Span progressSpan;
    private Runnable onProgressChange;

    public TasksComponent(TaskService taskService, UserService userService, CommentPermissionService permissionService) {
        this.taskService = taskService;
        this.userService = userService;
        this.permissionService = permissionService;
        this.onProgressChange = () -> {};

        addClassName("tasks-component");
        setPadding(true);
        setSpacing(true);

        // Progress indicator
        progressSpan = new Span();
        progressSpan.getStyle().set("font-weight", "600");

        // Grid for tasks
        tasksGrid = new Grid<>(Task.class, false);
        tasksGrid.setHeight("300px");
        tasksGrid.addClassName("tasks-grid");

        // Title column
        tasksGrid.addColumn(Task::getTitle)
                .setHeader("Task Title")
                .setFlexGrow(1);

        // Assigned to column
        tasksGrid.addColumn(task ->
            task.getAssignedTo() != null ? task.getAssignedTo().getUsername() : "Unassigned"
        )
                .setHeader("Assigned To")
                .setWidth("120px");

        // Completion toggle column
        tasksGrid.addComponentColumn(this::createCompletionToggle)
                .setHeader("Status")
                .setWidth("100px")
                .setFlexGrow(0);

        // Delete button column
        tasksGrid.addComponentColumn(this::createDeleteButton)
                .setHeader("Delete")
                .setWidth("80px")
                .setFlexGrow(0);

        // Form for adding new task
        TextField newTaskField = new TextField("New Task");
        newTaskField.setPlaceholder("Enter task title...");
        newTaskField.setWidthFull();

        ComboBox<User> assigneeCombo = new ComboBox<>("Assign to");
        assigneeCombo.setWidthFull();
        assigneeCombo.setItems(userService.getAllQAUsers());
        assigneeCombo.setItemLabelGenerator(User::getUsername);

        Button addTaskButton = new Button("Add Task");
        addTaskButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        addTaskButton.addClickListener(e -> {
            String title = newTaskField.getValue().trim();
            if (!title.isEmpty() && currentBug != null) {
                Task task = taskService.createTask(title, currentBug, currentUser);
                task.setAssignedTo(assigneeCombo.getValue());
                taskService.updateTask(task);

                refreshTasks();
                newTaskField.clear();
                assigneeCombo.clear();
            }
        });

        HorizontalLayout addTaskLayout = new HorizontalLayout(newTaskField, assigneeCombo, addTaskButton);
        addTaskLayout.setWidthFull();
        addTaskLayout.setAlignItems(Alignment.END);

        VerticalLayout taskFormLayout = new VerticalLayout(addTaskLayout, tasksGrid);
        taskFormLayout.setWidthFull();
        taskFormLayout.setPadding(false);
        taskFormLayout.setSpacing(true);

        detailsSection = new Details("Tasks (" + 0 + ")", taskFormLayout);
        detailsSection.setOpened(true);
        detailsSection.setWidthFull();

        add(progressSpan, detailsSection);
    }

    private com.vaadin.flow.component.Component createCompletionToggle(Task task) {
        Checkbox checkbox = new Checkbox();
        checkbox.setValue(task.getCompleted());
        checkbox.setEnabled(canModifyTask(task));

        checkbox.addValueChangeListener(e -> {
            task.setCompleted(e.getValue());
            taskService.updateTask(task);
            refreshTasks();
            onProgressChange.run();
        });

        return checkbox;
    }

    private com.vaadin.flow.component.Component createDeleteButton(Task task) {
        Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            taskService.deleteTask(task.getId());
            refreshTasks();
            onProgressChange.run();
        });
        deleteBtn.setEnabled(canModifyTask(task));
        return deleteBtn;
    }

    private boolean canModifyTask(Task task) {
        if (currentUser == null) return false;
        // Manager can always modify, or the assigned user
        return userService.isManager() ||
               (task.getAssignedTo() != null && task.getAssignedTo().getId().equals(currentUser.getId()));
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

        List<Task> tasks = taskService.getTasksForBug(currentBug.getId());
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

