package com.example.ui.view;

import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.presenter.UserPresenter;
import com.example.ui.component.UserForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;


@Route(value = "users", layout = MainLayout.class)
@RolesAllowed("ROLE_MANAGER")
@PageTitle("Users Management")
public class UsersView extends VerticalLayout {

    private final Grid<User> grid = new Grid<>(User.class, false);
    private final TextField searchField = new TextField("Search");
    private final ComboBox<UserRole> filterRole = new ComboBox<>("Filter by Role");
    private final ComboBox<Team> filterTeam = new ComboBox<>("Filter by Team");
    private final Button newUserButton = new Button("New User");
    private final HorizontalLayout statsLayout = new HorizontalLayout();

    private UserForm form;
    private final UserPresenter presenter;

    public UsersView(UserPresenter presenter) {
        this.presenter = presenter;
        addClassName("users-view");
        setSizeFull();
        getStyle().set("overflow", "hidden");
        setPadding(true);
        setSpacing(false);

        if (!presenter.isManager()) {
            add(new Span("Access denied. Only managers can view this page."));
            return;
        }

        form = new UserForm(presenter);
        form.setWidth("400px");
        form.setVisible(false);

        presenter.setView(this);
        presenter.setForm(form);

        configureGrid();
        configureFilters();

        HorizontalLayout toolbar = new HorizontalLayout(searchField, filterRole, filterTeam, newUserButton);
        toolbar.setAlignItems(FlexComponent.Alignment.END);

        HorizontalLayout mainContent = new HorizontalLayout(grid, form);
        mainContent.setFlexGrow(1, grid);
        mainContent.setSizeFull();
        mainContent.getStyle().set("overflow", "hidden");

        newUserButton.addClickListener(e -> {
            form.setUser(new User());
            form.setVisible(true);});

        add(
                new H2("Users Management"),
                statsLayout,
                toolbar,
                mainContent
        );
        expand(mainContent);
        presenter.loadUsers(null, null, null);
    }

    private void configureGrid() {
        grid.setWidthFull();
        grid.setHeight("100%");
        grid.getStyle().set("overflow", "auto");
        grid.addColumn(User::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(u -> u.getRole() != null ? u.getRole().getName() : "N/A").setHeader("Role");
        grid.addColumn(u ->
                u.getTeam() != null ? u.getTeam().getName() : "No Team"
        ).setHeader("Team");
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                form.setUser(e.getValue());
                form.setVisible(true);
            } else {
                form.setVisible(false);
            }
        });
    }

    private void configureFilters() {
        searchField.setPlaceholder("Filter by name...");
        searchField.addValueChangeListener(e -> presenter.loadUsers(e.getValue(), filterRole.getValue(), filterTeam.getValue()));
        searchField.setClearButtonVisible(true);

        filterRole.setItems(UserRole.values());
        filterRole.addValueChangeListener(e -> presenter.loadUsers(searchField.getValue(), e.getValue(), filterTeam.getValue()));
        filterRole.setClearButtonVisible(true);

        // Инициализация Team комбобокса через Presenter
        filterTeam.setItems(presenter.getAllTeams());
        filterTeam.setItemLabelGenerator(Team::getName);
        filterTeam.addValueChangeListener(e -> presenter.loadUsers(searchField.getValue(), filterRole.getValue(), e.getValue()));
        filterTeam.setClearButtonVisible(true);
    }

    public void showUsers(List<User> users) {
        grid.setItems(users);
    }

    public void clearSelection() {
        grid.asSingleSelect().clear();
        form.setVisible(false);
    }



    public void updateStats(List<User> allUsers) {
        statsLayout.removeAll();
        long devs = allUsers.stream().filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.DEV).count();
        long qas = allUsers.stream().filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.QA).count();
        long managers = allUsers.stream().filter(u -> u.getRole() != null && u.getRole().getName() == UserRole.MANAGER).count();

        statsLayout.add(
                createStatCard("Total", String.valueOf(allUsers.size())),
                createStatCard("Dev", String.valueOf(devs)),
                createStatCard("QA", String.valueOf(qas)),
                createStatCard("Managers", String.valueOf(managers))
        );
    }

    private Component createStatCard(String label, String value) {
        VerticalLayout card = new VerticalLayout(new Span(label), new Span(value));
        card.addClassNames(LumoUtility.Border.ALL, LumoUtility.Padding.SMALL, LumoUtility.BorderRadius.MEDIUM);
        card.setSpacing(false);
        card.setWidth("120px");
        return card;
    }
}