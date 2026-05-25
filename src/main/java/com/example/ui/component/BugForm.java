package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.BugPresenter;
import com.example.service.UserService;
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
    private final BugPresenter presenter;

    private final UserService userService;

    public BugForm(BugPresenter presenter, UserService userService) {
        this.presenter = presenter;
        this.userService = userService;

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

        binder.forField(status)
                .withValidator(s -> !status.isVisible() || s != null, "Status required")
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
        if (bug == null) {
            this.bug = new Bug();
            this.bug.setStatus(BugStatus.OPEN);
            delete.setEnabled(false);
            delete.setVisible(false);
            status.setVisible(false);
        } else {
            this.bug = bug;
            if(userService.isManager() || bug.getAssignee().getUsername().equals(SecurityContextHolder.getContext().getAuthentication().getName()) ){
                delete.setEnabled(true);
                delete.setVisible(true);
            }else{
                delete.setVisible(false);
                status.setVisible(false);
            }
            status.setVisible(true);
        }

        binder.readBean(this.bug);
    }


    private void save() {
        try {
            if(bug != null) {
                binder.writeBean(bug);
                presenter.saveBug(bug);
            }
        } catch (Exception e) {
            e.printStackTrace();
            createSaveErrorNotification().open();
        }
    }

    public Notification createSaveErrorNotification() {
        Notification notification = new Notification();
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);

        Icon icon = VaadinIcon.WARNING.create();
        Button closeBtn = new Button(VaadinIcon.CLOSE_SMALL.create(), event -> {
            notification.close();
        });
        HorizontalLayout layout = new HorizontalLayout(icon,
                new Text("Failed to create a bug"));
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