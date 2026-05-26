package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.BugPresenter;
import com.example.service.UserService;
import com.example.service.TaskService; // Добавлено
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.binder.ValidationResult; // Добавлено
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

public class BugForm extends VerticalLayout {

    private TextField title = new TextField("Title");
    private TextArea description = new TextArea("Description");

    private ComboBox<Severity> severity = new ComboBox<>("Severity");
    private ComboBox<BugStatus> status = new ComboBox<>("Status");
    private ComboBox<User> reporter = new ComboBox<>("Reporter");
    private ComboBox<User> assignee = new ComboBox<>("Assignee");

    private Button save = new Button("Save");
    private Button delete = new Button("Delete");

    private Binder<Bug> binder = new Binder<>(Bug.class);

    private Bug bug;
    private BugStatus originalStatus; // Добавлено для Workflow
    private final BugPresenter presenter;
    private final UserService userService;
    private final TaskService taskService; // Добавлено

    public BugForm(BugPresenter presenter, UserService userService, TaskService taskService) { // Добавлен taskService
        this.presenter = presenter;
        this.userService = userService;
        this.taskService = taskService;

        severity.setItems(Severity.values());
        status.setItems(BugStatus.values());

        reporter.setItems(userService.findAll());
        assignee.setItems(userService.getAllQAUsers());
        reporter.setItemLabelGenerator(User::getUsername);
        assignee.setItemLabelGenerator(User::getUsername);

        configureValidation();

        HorizontalLayout buttons = new HorizontalLayout(save, delete);
        save.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.EVENLY);
        save.setWidth("25%");
        delete.setWidth("25%");

        delete.setEnabled(false);

        status.setVisible(false);
        save.addClickListener(e -> save());
        delete.addClickListener(e -> confirmDeletion());

        FormLayout bugFormLayout = new FormLayout();
        bugFormLayout.add(
                title,
                description,
                severity,
                status,
                reporter,
                assignee,
                buttons
        );

        setHeight(null);
        setWidth("100%");
        setSpacing(true);
        setPadding(true);

        bugFormLayout.setWidthFull();

        add(bugFormLayout);
    }

    private void configureValidation() {
        binder.forField(title)
                .asRequired("Title required")
                .bind(Bug::getTitle, Bug::setTitle);

        binder.forField(severity)
                .asRequired("Severity required")
                .bind(Bug::getSeverity, Bug::setSeverity);

        // ОБНОВЛЕННАЯ ВАЛИДАЦИЯ СТАТУСА
        binder.forField(status)
                .withValidator((newStatus, context) -> {
                    if (newStatus == null) return !status.isVisible() ? ValidationResult.ok() : ValidationResult.error("Status required");

                    boolean isManager = userService.isManager();

                    // 1. Проверка невыполненных тасков для DONE
                    if (newStatus == BugStatus.DONE && bug != null && bug.getId() != null) {
                        if (taskService.hasIncompleteTasks(bug.getId())) {
                            return ValidationResult.error("Cannot set to DONE: all tasks must be completed");
                        }
                    }

                    // 2. Workflow переходы (только для НЕ менеджеров)
                    if (!isManager && originalStatus != null && newStatus != originalStatus) {
                        if (originalStatus == BugStatus.DONE && newStatus == BugStatus.OPEN) {
                            return ValidationResult.error("Only manager can re-open DONE bug");
                        }
                        if (originalStatus == BugStatus.TESTING && newStatus == BugStatus.OPEN) {
                            return ValidationResult.error("Only manager can return to OPEN from TESTING");
                        }
                        if (originalStatus == BugStatus.OPEN && newStatus == BugStatus.DONE) {
                            return ValidationResult.error("Only manager can skip directly to DONE");
                        }
                    }

                    return ValidationResult.ok();
                })
                .bind(Bug::getStatus, Bug::setStatus);

        binder.forField(reporter)
                .withValidator(user -> !reporter.isVisible() || user != null, "Reporter required")
                .bind(Bug::getReporter, Bug::setReporter);

        binder.forField(assignee)
                .withValidator(user -> !assignee.isVisible() || user != null, "Assignee required")
                .bind(Bug::getAssignee, Bug::setAssignee);

        binder.forField(description)
                .bind(Bug::getDescription, Bug::setDescription);

        binder.addStatusChangeListener(event ->
                save.setEnabled(binder.isValid())
        );
    }

    public void configureForRole(boolean manager, List<User> users, List<User> qas) {
        reporter.setVisible(manager);
        assignee.setVisible(manager);

        if (manager) {
            reporter.setItems(users);
            assignee.setItems(qas);
            reporter.setItemLabelGenerator(User::getUsername);
            assignee.setItemLabelGenerator(User::getUsername);
        }
    }

    public void setBug(Bug bug) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean isManager = userService.isManager();

        boolean isNewBug = (bug == null || bug.getId() == null);

        if (isNewBug) {
            this.bug = new Bug();
            this.bug.setStatus(BugStatus.OPEN);
            this.originalStatus = BugStatus.OPEN; // Добавлено

            status.setVisible(false);
            delete.setVisible(false);
            save.setVisible(true);

            setupFieldsReadOnly(false);


        } else {
            this.bug = bug;
            this.originalStatus = bug.getStatus(); // Добавлено

            boolean isAssignee = bug.getAssignee() != null &&
                    bug.getAssignee().getUsername().equals(currentUsername);

            boolean canEdit = isManager || isAssignee;
            boolean canDelete = isManager;

            status.setVisible(true);
            delete.setVisible(canDelete);
            delete.setEnabled(canDelete);

            save.setVisible(canEdit);

            setupFieldsReadOnly(!canEdit);

            reporter.setReadOnly(!isManager);
            assignee.setReadOnly(!isManager);
        }

        binder.readBean(this.bug);
    }

    private void setupFieldsReadOnly(boolean readOnly) {
        title.setReadOnly(readOnly);
        description.setReadOnly(readOnly);
        severity.setReadOnly(readOnly);
        status.setReadOnly(readOnly);
        reporter.setReadOnly(readOnly);
        assignee.setReadOnly(readOnly);
    }

    private void save() {
        try {
            if(bug != null) {
                binder.writeBean(bug);
                presenter.saveBug(bug);
                this.originalStatus = bug.getStatus(); // Обновляем после успеха
            }
        } catch (ValidationException e) {
            // Ошибки валидации (включая workflow) будут подсвечены в UI автоматически
        } catch (Exception e) {
            e.printStackTrace();
            createSaveErrorNotification("Failed to save bug").open();
        }
    }

    public Notification createSaveErrorNotification(String text) {
        Notification notification = new Notification();
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);

        Icon icon = VaadinIcon.WARNING.create();
        Button closeBtn = new Button(VaadinIcon.CLOSE_SMALL.create(), event -> {
            notification.close();
        });
        HorizontalLayout layout = new HorizontalLayout(icon,
                new Text(text));
        layout.addToEnd(closeBtn);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMinWidth("350px");

        notification.add(layout);

        notification.setPosition(Notification.Position.BOTTOM_CENTER);

        return notification;
    }

    public void confirmDeletion(){
        ConfirmDialog dialog = new ConfirmDialog();

        dialog.setHeader("Deleting bug");
        dialog.setText("Are you sure you want to delete bug: '" + bug.getTitle() + "'?");

        dialog.setCancelable(true);
        dialog.setCancelText("Cancel");

        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");

        dialog.addConfirmListener(event -> {
            presenter.deleteBug(this.bug);
        });

        dialog.open();
    }
}