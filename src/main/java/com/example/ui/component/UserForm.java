package com.example.ui.component;

import com.example.model.Role;
import com.example.model.Team;
import com.example.model.User;
import com.example.presenter.UserPresenter;
import com.example.repository.RoleRepository;
import com.example.repository.TeamRepository;
import com.example.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class UserForm extends VerticalLayout {

    private TextField username = new TextField("Username");
    private ComboBox<Role> role = new ComboBox<>("Role");
    private ComboBox<Team> team = new ComboBox<>("Team");
    private Button save = new Button("Save");
    private Button delete = new Button("Delete");
    private Button cancel = new Button("Cancel");

    private Binder<User> binder = new Binder<>(User.class);
    private User user;
    private final UserPresenter presenter;
    private final UserService userService;
    //private final Team teamRepository;

    public UserForm(UserPresenter presenter, RoleRepository roleRepository, UserService userService) {
        this.presenter = presenter;
        this.userService = userService;

        addClassNames(LumoUtility.Background.CONTRAST_5, LumoUtility.Padding.MEDIUM, LumoUtility.BorderRadius.MEDIUM);

        role.setItems(roleRepository.findAll());
        role.setItemLabelGenerator(r -> r.getName().toString());


        binder.bindInstanceFields(this);

        HorizontalLayout buttons = new HorizontalLayout(save, delete, cancel);
        save.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(e -> save());
        delete.addClickListener(e -> presenter.deleteUser(user));
        cancel.addClickListener(e -> {
            setVisible(false);
            presenter.loadUsers(null, null, null);
        });

        FormLayout formLayout = new FormLayout(username, role);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        add(formLayout, buttons);
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getId() != null) {
            binder.readBean(user);
            delete.setVisible(true);
        } else {
            this.user = new User();
            binder.readBean(this.user);
            delete.setVisible(false);
        }
    }

    public void clearForm() {
        setUser(new User());
    }

    public void showReassignDialog(User userToDelete, int bugCount) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Reassign Bugs and Tasks");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);

        Paragraph message = new Paragraph(
                "This user has " + bugCount + " assigned bug(s) and task(s). " +
                        "Please select another user to reassign them to:"
        );

        ComboBox<User> reassignCombo = new ComboBox<>("Assign to");
        reassignCombo.setWidthFull();
        reassignCombo.setItems(getAvailableUsers(userToDelete));
        reassignCombo.setItemLabelGenerator(User::getUsername);

        Button confirmButton = new Button("Reassign and Delete", e -> {
            User newAssignee = reassignCombo.getValue();
            if (newAssignee != null) {
                presenter.deleteUserWithReassignment(userToDelete, newAssignee);
                dialog.close();
                Notification.show("User deleted and assignments reassigned");
            } else {
                Notification.show("Please select a user to reassign to", 3000, Notification.Position.TOP_CENTER);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        Button cancelButton = new Button("Cancel", e -> dialog.close());
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons = new HorizontalLayout(confirmButton, cancelButton);

        content.add(message, reassignCombo, buttons);
        dialog.add(content);
        dialog.open();
    }

    private java.util.List<User> getAvailableUsers(User excludeUser) {
        return userService.findAll().stream()
                .filter(u -> !u.getId().equals(excludeUser.getId()))
                .toList();
    }

    private void save() {
        try {
            if (this.user == null) {
                this.user = new User();
            }
            binder.writeBean(user);
            presenter.saveUser(user);

        } catch (Exception e) {
            Notification.show("Error while saving user");
            throw new RuntimeException(e);
        }
    }
}