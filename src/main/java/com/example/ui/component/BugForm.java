package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.BugPresenter;
import com.example.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.util.List;

public class BugForm extends FormLayout {

    private TextField title = new TextField("Title");
    private TextArea description = new TextArea("Description");

    private ComboBox<Severity> severity =
            new ComboBox<>("Severity");

    private ComboBox<BugStatus> status =
            new ComboBox<>("Status");

    private ComboBox<User> reporter =
            new ComboBox<>("Reporter");

    private ComboBox<User> assignee =
            new ComboBox<>("Assignee");

    private Button save = new Button("Save");
    private Button delete = new Button("Delete");

    private Binder<Bug> binder = new Binder<>(Bug.class);

    private Bug bug;
    private final BugPresenter presenter;

    UserService userService;


    public BugForm(BugPresenter presenter, UserService userService) {

        this.presenter = presenter;

        severity.setItems(Severity.values());
        status.setItems(BugStatus.values());


        reporter.setItems(userService.findAll());
        assignee.setItems(userService.getAllQAUsers());
        reporter.setItemLabelGenerator(User::getUsername);
        assignee.setItemLabelGenerator(User::getUsername);

        configureValidation();

        //save.setEnabled(false);
        delete.setEnabled(false);

        save.addClickListener(e -> save());
        delete.addClickListener(e -> presenter.deleteBug(bug));

        add(
                title,
                description,
                severity,
                status,
                reporter,
                assignee,
                save,
                delete
        );
    }


    private void configureValidation() {

        binder.forField(title)
                .asRequired("Title required")
                .bind(Bug::getTitle, Bug::setTitle);

        binder.forField(severity)
                .asRequired("Severity required")
                .bind(Bug::getSeverity, Bug::setSeverity);

        binder.forField(status)
                .asRequired("Status required")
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


    public void configureForRole(boolean manager,
                                 List<User> users,
                                 List<User> qas) {

        reporter.setVisible(manager);
        assignee.setVisible(manager);

        if (manager) {
            reporter.setItems(users);
            assignee.setItems(qas);
            
            // Устанавливаем генератор для лучшего отображения
            reporter.setItemLabelGenerator(User::getUsername);
            assignee.setItemLabelGenerator(User::getUsername);
        }
    }


    public void setBug(Bug bug) {

        if (bug == null) {
            this.bug = new Bug();
            delete.setEnabled(false);
        } else {
            this.bug = bug;
            delete.setEnabled(true);
        }

        binder.setBean(this.bug);
    }


    private void save() {

        try {
            binder.writeBean(bug);
            presenter.saveBug(bug);

        } catch (ValidationException e) {
            e.printStackTrace();
        }
    }
}