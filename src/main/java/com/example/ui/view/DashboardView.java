package com.example.ui.view;


import com.example.model.enums.BugStatus;
import com.example.presenter.DashboardPresenter;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

import java.util.Map;

@Route(value = "dashboard", layout = MainLayout.class)
@PermitAll
@PageTitle("Dashboard")
public class DashboardView extends VerticalLayout {

    private final DashboardPresenter presenter;

    public DashboardView(DashboardPresenter presenter) {
        this.presenter = presenter;

        addClassName("dashboard-view");
        setSpacing(true);
        setPadding(true);
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        add(new H2("Bug Tracker Dashboard"));

        createStatisticCards();
        createStatusGrid();
    }

    private void createStatisticCards() {
        HorizontalLayout cards = new HorizontalLayout();
        cards.setSpacing(true);
        cards.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        cards.setWidthFull();

        cards.add(
                createCard("Total Bugs", String.valueOf(presenter.getTotalBugs())),
                createCard("Open Bugs", String.valueOf(presenter.getOpenBugs())),
                createCard("Assigned to Me", String.valueOf(presenter.getAssignedToMeBugs())),
                createCard("High Severity", String.valueOf(presenter.getHighSeverityBugs()))
        );

        add(cards);
    }

    private VerticalLayout createCard(String label, String value) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("dashboard-card");
        card.setSpacing(false);
        card.setPadding(true);
        card.setAlignItems(Alignment.CENTER);
        card.setMinWidth("200px");
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "4px")
                .set("background-color", "var(--lumo-primary-color-10pct)");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XLARGE);
        valueSpan.getStyle().set("font-weight", "bold");

        Span labelSpan = new Span(label);
        labelSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");

        card.add(valueSpan, labelSpan);

        return card;
    }

    private void createStatusGrid() {
        Map<BugStatus, Long> bugsByStatus = presenter.getBugsByStatus();

        add(new H2("Bugs by Status"));

        Grid<StatusItem> grid = new Grid<>();
        grid.addColumn(StatusItem::getStatus).setHeader("Status");
        grid.addColumn(StatusItem::getCount).setHeader("Count");

        var items = bugsByStatus.entrySet().stream()
                .map(e -> new StatusItem(e.getKey().toString(), e.getValue()))
                .toList();

        grid.setItems(items);
        add(grid);
    }

    private static class StatusItem {
        private String status;
        private Long count;

        public StatusItem(String status, Long count) {
            this.status = status;
            this.count = count;
        }

        public String getStatus() {
            return status;
        }

        public Long getCount() {
            return count;
        }
    }
}
