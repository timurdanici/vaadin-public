package com.example.ui.view;

import com.example.model.Role;
import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.repository.RoleRepository;
import com.example.service.UserService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.stream.Collectors;

@Route(value = "users", layout = MainLayout.class)
@PermitAll
@PageTitle("Users Management")
public class UsersView extends VerticalLayout {

    private final UserService userService;
    private final RoleRepository roleRepository;
    private Grid<User> grid;
    private Button newUserButton;
    private ComboBox<UserRole> filterRole;
    private Button resetFilterButton;
    private TextField searchField;

    private HorizontalLayout statsLayout;

    public UsersView(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;

        // Check if user is manager
        if (!userService.isManager()) {
            add(new Span("Access denied. Only managers can view this page."));
            return;
        }

        createHeader();
        createFilters();
        createGrid();
        createStats();
        refreshData();
    }

    private void createHeader() {
        H2 title = new H2("Users Management");
        newUserButton = new Button("New User", click -> openUserDialog(null));
        newUserButton.addThemeVariants();

        HorizontalLayout header = new HorizontalLayout(title, newUserButton);
        header.setAlignItems(Alignment.CENTER);
        header.expand(title);
        add(header);
    }

    private void createFilters() {
        searchField = new TextField("Search");
        searchField.setPlaceholder("Search by username...");
        searchField.setWidth("250px");
        searchField.addValueChangeListener(e -> refreshData(e.getValue()));

        filterRole = new ComboBox<>("Filter by Role");
        filterRole.setItems(UserRole.values());
        filterRole.setWidth("200px");
        filterRole.addValueChangeListener(e -> refreshData());

        resetFilterButton = new Button("Reset", click -> {
            searchField.clear();
            filterRole.clear();
            refreshData();
        });

        HorizontalLayout filters = new HorizontalLayout(searchField, filterRole, resetFilterButton);
        filters.setAlignItems(Alignment.END);
        add(filters);
    }

    private void createGrid() {
        grid = new Grid<>(User.class, false);
        grid.setHeight("400px");

        // ID Column
        grid.addColumn(user -> user.getId())
                .setHeader("ID")
                .setWidth("60px")
                .setSortable(true);

        // Username Column
        grid.addColumn(User::getUsername)
                .setHeader("Username")
                .setWidth("200px")
                .setSortable(true);

        // Role Column
        grid.addColumn(user -> user.getRole() != null ? user.getRole().getName() : "N/A")
                .setHeader("Role")
                .setWidth("120px")
                .setSortable(true);

        // Edit Button Column
        grid.addComponentColumn(user -> createEditButton(user))
                .setHeader("Actions")
                .setWidth("100px")
                .setFlexGrow(0);

        // Delete Button Column
        grid.addComponentColumn(user -> createDeleteButton(user))
                .setWidth("80px")
                .setFlexGrow(0);

        add(grid);
    }

    private Component createEditButton(User user) {
        Button edit = new Button(new Icon(VaadinIcon.EDIT));
        edit.addClickListener(click -> openUserDialog(user));
        edit.getThemeNames().add("icon");
        return edit;
    }

    private Component createDeleteButton(User user) {
        Button delete = new Button(new Icon(VaadinIcon.TRASH));
        delete.addClickListener(click -> openDeleteConfirmation(user));
        delete.getThemeNames().add("icon");
        delete.getThemeNames().add("error");
        return delete;
    }

    private void openUserDialog(User user) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(user == null ? "Create User" : "Edit User");
        dialog.setWidth("400px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        TextField usernameField = new TextField("Username");
        usernameField.setWidthFull();
        if (user != null) {
            usernameField.setValue(user.getUsername());
        }

        ComboBox<Role> roleCombo = new ComboBox<>("Role");
        roleCombo.setItemLabelGenerator(r -> r.getName().toString());
        List<Role> roles = roleRepository.findAll();
        roleCombo.setItems(roles);
        roleCombo.setWidthFull();
        if (user != null && user.getRole() != null) {
            roleCombo.setValue(user.getRole());
        }

        content.add(usernameField, roleCombo);

        User finalUser = user;
        Button saveButton = new Button("Save", click -> {
            if (usernameField.getValue().isEmpty()) {
                usernameField.setInvalid(true);
                usernameField.setErrorMessage("Username cannot be empty");
                return;
            }

            if (roleCombo.getValue() == null) {
                roleCombo.setInvalid(true);
                return;
            }

            User userToSave;
            if (finalUser == null) {
                userToSave = new User(usernameField.getValue(), roleCombo.getValue());
            } else {
                userToSave = finalUser;
                userToSave.setUsername(usernameField.getValue());
                userToSave.setRole(roleCombo.getValue());
            }

            userService.save(userToSave);
            dialog.close();
            refreshData();
        });

        Button cancelButton = new Button("Cancel", click -> dialog.close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        buttons.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(content);
        dialog.getFooter().add(buttons);
        dialog.open();
    }

    private void openDeleteConfirmation(User user) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete User");
        dialog.setText("Are you sure you want to delete user '" + user.getUsername() + "'?");
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);
        dialog.addConfirmListener(event -> {
            userService.delete(user);
            refreshData();
        });
        dialog.open();
    }

    private void createStats() {
        statsLayout = new HorizontalLayout();
        statsLayout.addClassNames(
                LumoUtility.Gap.MEDIUM,
                LumoUtility.Padding.Vertical.MEDIUM
        );
        add(statsLayout);
    }

    private void updateStats() {
        statsLayout.removeAll();

        List<User> allUsers = userService.findAll();

        long devCount = allUsers.stream()
                .filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.DEV)
                .count();
        long qaCount = allUsers.stream()
                .filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.QA)
                .count();
        long managerCount = allUsers.stream()
                .filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.MANAGER)
                .count();

        statsLayout.add(
                createStatCard("Total Users", String.valueOf(allUsers.size())),
                createStatCard("Developers", String.valueOf(devCount)),
                createStatCard("QA", String.valueOf(qaCount)),
                createStatCard("Managers", String.valueOf(managerCount))
        );
    }

    private Component createStatCard(String label, String value) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames(
                LumoUtility.Border.ALL,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.Padding.MEDIUM,
                LumoUtility.BoxSizing.BORDER
        );
        card.setSpacing(false);
        card.setPadding(false);

        Span labelSpan = new Span(label);
        labelSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.FontWeight.BOLD);

        card.add(labelSpan, valueSpan);
        return card;
    }

    private void refreshData() {
        refreshData("");
    }

    private void refreshData(String searchTerm) {
        List<User> users = userService.findAll();

        // Apply search filter
        if (searchTerm != null && !searchTerm.isEmpty()) {
            String lowerSearchTerm = searchTerm.toLowerCase();
            users = users.stream()
                    .filter(u -> u.getUsername() != null && u.getUsername().toLowerCase().contains(lowerSearchTerm))
                    .collect(Collectors.toList());
        }

        // Apply role filter
        if (filterRole.getValue() != null) {
            users = users.stream()
                    .filter(u -> u.getRole() != null && u.getRole().getName() == filterRole.getValue())
                    .collect(Collectors.toList());
        }

        grid.setItems(users);
        updateStats();
    }
}







