package com.example.ui.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.router.RouterLink;

@Route("")
public class MainLayout extends AppLayout {

    public MainLayout() {

        addToNavbar(new H1("Bug Tracker"));

        addToDrawer(
                new RouterLink("Bugs", BugListView.class),
                new RouterLink("Dashboard", DashboardView.class)
        );
    }
}
