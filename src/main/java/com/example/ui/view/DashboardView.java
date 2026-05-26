package com.example.ui.view;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.DashboardPresenter;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.dashboard.Dashboard;
import com.vaadin.flow.component.dashboard.DashboardWidget;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;


import java.util.Map;

@Route(value = "dashboard", layout = MainLayout.class)
@PageTitle("Dashboard")
@PermitAll
public class DashboardView extends VerticalLayout {

    private final DashboardPresenter presenter;

    public DashboardView(DashboardPresenter presenter) {

        this.presenter = presenter;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        H2 title = new H2("Bug Tracker Analytics");
        title.addClassNames(
                LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.Margin.Start.MEDIUM
        );

        Dashboard dashboard = new Dashboard();
        dashboard.setMinimumColumnWidth("260px");
        dashboard.setMaximumColumnCount(3);
        dashboard.setWidthFull();

        // KPI widgets
        dashboard.add(createKpiWidget(
                "Total Bugs",
                String.valueOf(presenter.getTotalBugs()),
                VaadinIcon.BUG
        ));

        dashboard.add(createKpiWidget(
                "Open Bugs",
                String.valueOf(presenter.getOpenBugs()),
                VaadinIcon.WARNING
        ));

        dashboard.add(createKpiWidget(
                "Critical Bugs",
                String.valueOf(presenter.getCriticalBugs()),
                VaadinIcon.FIRE
        ));

        // Bugs by status
        DashboardWidget statusWidget =
                new DashboardWidget("Bugs by Status");

        statusWidget.setContent(createStatusChart());

        dashboard.add(statusWidget);

        // Severity distribution
        DashboardWidget severityWidget =
                new DashboardWidget("Severity Distribution");

        severityWidget.setContent(createSeverityChart());

        dashboard.add(severityWidget);

        // Team workload
        DashboardWidget workloadWidget =
                new DashboardWidget("Developer Workload");

        workloadWidget.setContent(createWorkloadChart());

        dashboard.add(workloadWidget);

        // Recent bugs
        DashboardWidget recentWidget =
                new DashboardWidget("Recent Bugs");

        recentWidget.setContent(createRecentBugsGrid());
        recentWidget.setColspan(2);

        dashboard.add(recentWidget);

        // Activity chart
        DashboardWidget activityWidget =
                new DashboardWidget("Bug Activity");

        activityWidget.setContent(createActivityChart());
        activityWidget.setColspan(3);

        dashboard.add(activityWidget);

        add(title, dashboard);
    }

    private DashboardWidget createKpiWidget(
            String title,
            String value,
            VaadinIcon icon
    ) {

        DashboardWidget widget = new DashboardWidget(title);

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        Icon i = icon.create();
        i.setSize("32px");

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(
                LumoUtility.FontSize.XXXLARGE,
                LumoUtility.FontWeight.BOLD
        );

        layout.add(i, valueSpan);

        widget.setContent(layout);

        return widget;
    }

    private Component createRecentBugsGrid() {

        Grid<Bug> grid = new Grid<>(Bug.class, false);

        grid.addColumn(Bug::getTitle)
                .setHeader("Title")
                .setAutoWidth(true);

        grid.addColumn(b -> b.getSeverity().name())
                .setHeader("Severity");

        grid.addColumn(b -> b.getStatus().name())
                .setHeader("Status");

        grid.addColumn(b -> b.getReporterName())
                .setHeader("Reporter");

        grid.setItems(presenter.getRecentBugs());

        grid.setAllRowsVisible(true);

        return grid;
    }

    private Chart createStatusChart() {

        Chart chart = new Chart(ChartType.PIE);

        Configuration conf = chart.getConfiguration();

        DataSeries series = new DataSeries();

        Map<BugStatus, Long> data =
                presenter.getBugsByStatus();

        data.forEach((status, count) ->
                series.add(
                        new DataSeriesItem(
                                status.name(),
                                count
                        )
                )
        );

        conf.setSeries(series);

        return chart;
    }

    private Chart createSeverityChart() {

        Chart chart = new Chart(ChartType.COLUMN);

        Configuration conf = chart.getConfiguration();

        XAxis xAxis = new XAxis();

        xAxis.setCategories(
                "LOW",
                "MEDIUM",
                "HIGH",
                "CRITICAL"
        );

        conf.addxAxis(xAxis);

        ListSeries series = new ListSeries("Bugs");

        Map<Severity, Long> data =
                presenter.getBugsBySeverity();

        series.addData(
                data.getOrDefault(Severity.LOW, 0L)
        );

        series.addData(
                data.getOrDefault(Severity.MEDIUM, 0L)
        );

        series.addData(
                data.getOrDefault(Severity.HIGH, 0L)
        );

        series.addData(
                data.getOrDefault(Severity.CRITICAL, 0L)
        );

        conf.addSeries(series);

        return chart;
    }

    private Chart createWorkloadChart() {

        Chart chart = new Chart(ChartType.BAR);

        Configuration conf = chart.getConfiguration();

        XAxis xAxis = new XAxis();

        Map<String, Long> workload =
                presenter.getDeveloperWorkload();

        xAxis.setCategories(
                workload.keySet().toArray(new String[0])
        );

        conf.addxAxis(xAxis);

        ListSeries series = new ListSeries(
                "Assigned Bugs",
                workload.values().toArray(new Number[0])
        );

        conf.addSeries(series);

        return chart;
    }

    private Chart createActivityChart() {

        Chart chart = new Chart(ChartType.AREA);

        Configuration conf = chart.getConfiguration();

        XAxis xAxis = new XAxis();

        xAxis.setCategories(
                "Mon",
                "Tue",
                "Wed",
                "Thu",
                "Fri",
                "Sat",
                "Sun"
        );

        conf.addxAxis(xAxis);

        conf.addSeries(
                new ListSeries(
                        "Created",
                        12,
                        18,
                        9,
                        24,
                        15,
                        7,
                        5
                )
        );

        conf.addSeries(
                new ListSeries(
                        "Resolved",
                        5,
                        7,
                        10,
                        13,
                        16,
                        6,
                        4
                )
        );

        return chart;
    }
}