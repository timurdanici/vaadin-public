package com.example.ui.component;
import com.example.model.Bug;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.BugPresenter;
import com.example.service.TeamService;
import com.example.service.UserService;
import com.example.service.TaskService;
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
import com.vaadin.flow.data.binder.ValidationResult;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
public class BugForm extends VerticalLayout {
    private TextField title = new TextField("Title");
    private TextArea description = new TextArea("Description");

    private ComboBox<Severity> severity = new ComboBox<>("Severity");
    private ComboBox<BugStatus> status = new ComboBox<>("Status");
    private ComboBox<Team> team = new ComboBox<>("Team");
    private ComboBox<User> reporter = new ComboBox<>("Reporter");
    private ComboBox<User> assignee = new ComboBox<>("Assignee");

    private Button save = new Button("Save");
    private Button delete = new Button("Delete");

    private Binder<Bug> binder = new Binder<>(Bug.class);

    private Bug bug;
    private BugStatus originalStatus;
    private final BugPresenter presenter;
    private final UserService userService;
    private final TaskService taskService;
    private final TeamService teamService;

    public BugForm(BugPresenter presenter, UserService userService, TaskService taskService,  TeamService teamService) {
        this.presenter = presenter;
        this.userService = userService;
        this.taskService = taskService;
        this.teamService = teamService;

        severity.setItems(Severity.values());
        status.setItems(BugStatus.values());

        team.setItems(teamService.findAll());
        team.setItemLabelGenerator(Team::getName);

        reporter.setEnabled(false);
        assignee.setEnabled(false);

        reporter.setItemLabelGenerator(User::getUsername);
        assignee.setItemLabelGenerator(User::getUsername);

        team.addValueChangeListener(event -> {

            Team selectedTeam = event.getValue();

            reporter.clear();
            assignee.clear();

            if (selectedTeam == null) {

                reporter.setEnabled(false);
                assignee.setEnabled(false);

                reporter.setItems(List.of());
                assignee.setItems(List.of());

                return;
            }

            reporter.setEnabled(true);
            assignee.setEnabled(true);

            reporter.setItems(
                    userService.findUsersByTeam(selectedTeam)
            );

            assignee.setItems(
                    userService.findQAUsersByTeam(selectedTeam)
            );
        });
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
                team,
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

        binder.forField(status)
                .withValidator((newStatus, context) -> {
                    if (newStatus == null) return !status.isVisible() ? ValidationResult.ok() : ValidationResult.error("Status required");

                    boolean isManager = userService.isManager();
                    if (newStatus == BugStatus.DONE && bug != null && bug.getId() != null) {
                        if (taskService.hasIncompleteTasks(bug.getId())) {
                            return ValidationResult.error("Cannot set to DONE: all tasks must be completed");
                        }
                    }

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

        binder.forField(team)

                .withValidator(value ->
                                !team.isVisible() || value != null,
                        "Team required")
                .bind(Bug::getTeam, Bug::setTeam);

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

        User currentUser = userService.getCurrentUser();

        boolean isManager = userService.isManager();
        boolean isTeamLead = userService.isTeamLead();

        boolean isNewBug = (bug == null || bug.getId() == null);

        if (isNewBug) {

            this.bug = new Bug();

            this.bug.setStatus(BugStatus.OPEN);

            this.originalStatus = BugStatus.OPEN;

            status.setVisible(false);

            delete.setVisible(false);

            save.setVisible(true);

            if (!isManager) {
                this.bug.setTeam(currentUser.getTeam());
                team.setValue(currentUser.getTeam());
            }

            boolean canManageUsers =
                    isManager || isTeamLead;

            reporter.setVisible(canManageUsers);

            assignee.setVisible(canManageUsers);

            team.setVisible(true);

            if (isTeamLead && !isManager) {
                team.setValue(currentUser.getTeam());
            }

            if (isManager) {

                team.setReadOnly(false);

                reporter.setItems(userService.findAll());

                assignee.setItems(
                        userService.getAllQAUsers()
                );

            } else if (isTeamLead) {

                team.setReadOnly(true);

                team.setValue(currentUser.getTeam());

                reporter.setEnabled(true);
                assignee.setEnabled(true);

                reporter.setItems(
                        userService.findUsersByTeam(
                                currentUser.getTeam()
                        )
                );

                assignee.setItems(
                        userService.findQAUsersByTeam(
                                currentUser.getTeam()
                        )
                );

            } else {

                team.setReadOnly(true);

                reporter.setVisible(false);

                assignee.setVisible(false);
            }

            setupFieldsReadOnly(false);

        } else {

            this.bug = bug;

            this.originalStatus = bug.getStatus();

            boolean sameTeam =
                    bug.getTeam() != null
                            && currentUser.getTeam() != null
                            && bug.getTeam().getId().equals(
                            currentUser.getTeam().getId()
                    );

            boolean isAssignee =
                    bug.getAssignee() != null
                            && bug.getAssignee()
                            .getUsername()
                            .equals(currentUser.getUsername());

            boolean canEdit =
                    isManager
                            || (isTeamLead && sameTeam)
                            || isAssignee;

            boolean canDelete =
                    isManager
                            || (isTeamLead && sameTeam);

            status.setVisible(true);

            delete.setVisible(canDelete);

            delete.setEnabled(canDelete);

            save.setVisible(canEdit);

            setupFieldsReadOnly(!canEdit);

            team.setVisible(true);

            if (isManager) {

                team.setReadOnly(false);

                reporter.setReadOnly(false);

                assignee.setReadOnly(false);

            } else if (isTeamLead && sameTeam) {

                team.setReadOnly(true);

                reporter.setReadOnly(false);

                assignee.setReadOnly(false);

                reporter.setItems(
                        userService.findUsersByTeam(
                                currentUser.getTeam()
                        )
                );

                assignee.setItems(
                        userService.findQAUsersByTeam(
                                currentUser.getTeam()
                        )
                );

            } else {

                team.setReadOnly(true);

                reporter.setReadOnly(true);

                assignee.setReadOnly(true);

                reporter.setVisible(false);
                assignee.setVisible(false);
            }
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
                this.originalStatus = bug.getStatus();
            }
        } catch (ValidationException e) {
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