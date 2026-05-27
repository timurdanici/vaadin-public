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
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
        getStyle().set("background-color", "#f5f5f5");

        // Заголовок
        H2 title = new H2("Bug Tracker Dashboard");
        title.addClassNames(
                LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.Margin.Start.MEDIUM,
                LumoUtility.TextColor.PRIMARY
        );
        title.getStyle().set("font-weight", "600");

        // Dashboard основной
        Dashboard dashboard = new Dashboard();
        dashboard.setMinimumColumnWidth("260px");
        dashboard.setMaximumColumnCount(4);
        dashboard.setWidthFull();
        dashboard.addClassNames(LumoUtility.Padding.MEDIUM);

        // ============== KPI WIDGETS ==============

        // Total Bugs - Blue
        dashboard.add(createKpiWidget(
                "Total Bugs",
                String.valueOf(presenter.getTotalBugs()),
                VaadinIcon.BUG,
                "#3498db"
        ));

        // Open Bugs - Orange
        dashboard.add(createKpiWidget(
                "Open Bugs",
                String.valueOf(presenter.getOpenBugs()),
                VaadinIcon.EXCLAMATION_CIRCLE,
                "#f39c12"
        ));

        // Critical Bugs - Red
        dashboard.add(createKpiWidget(
                "Critical Bugs",
                String.valueOf(presenter.getCriticalBugs()),
                VaadinIcon.FIRE,
                "#e74c3c"
        ));

        // Resolved Rate - Green
        dashboard.add(createKpiWidget(
                "Resolution Rate",
                String.format("%.1f%%", presenter.getResolutionRate()),
                VaadinIcon.CHECK_CIRCLE,
                "#2ecc71"
        ));

        // Closed Bugs
        dashboard.add(createKpiWidget(
                "Closed Bugs",
                String.valueOf(presenter.getClosedBugs()),
                VaadinIcon.CHECK,
                "#27ae60"
        ));

        // In Progress
        dashboard.add(createKpiWidget(
                "In Progress",
                String.valueOf(presenter.getInProgressBugs()),
                VaadinIcon.CIRCLE,
                "#9b59b6"
        ));

        // High Priority
        dashboard.add(createKpiWidget(
                "High Priority",
                String.valueOf(presenter.getHighPriorityBugs()),
                VaadinIcon.WARNING,
                "#e67e22"
        ));

        // Avg Resolution Time (hours)
        dashboard.add(createKpiWidget(
                "Avg Resolution",
                String.format("%.1f h", presenter.getAverageResolutionTime()),
                VaadinIcon.CLOCK,
                "#34495e"
        ));

        // ============== CHARTS ==============

        // Bugs by Status - Pie Chart
        DashboardWidget statusWidget = new DashboardWidget("Bugs by Status");
        statusWidget.setContent(createStatusChart());
        dashboard.add(statusWidget);

        // Severity Distribution - Column Chart
        DashboardWidget severityWidget = new DashboardWidget("Severity Distribution");
        severityWidget.setContent(createSeverityChart());
        dashboard.add(severityWidget);

        // Developer Workload - Bar Chart
        DashboardWidget workloadWidget = new DashboardWidget("Developer Workload");
        workloadWidget.setContent(createWorkloadChart());
        dashboard.add(workloadWidget);

        // Activity Trend - Area Chart
        DashboardWidget activityWidget = new DashboardWidget("Weekly Activity Trend");
        activityWidget.setContent(createActivityChart());
        activityWidget.setColspan(2);
        dashboard.add(activityWidget);

        // Recent Bugs Table
        DashboardWidget recentWidget = new DashboardWidget("Recent Bugs");
        recentWidget.setContent(createRecentBugsGrid());
        recentWidget.setColspan(2);
        dashboard.add(recentWidget);

        add(title, dashboard);
    }

    private DashboardWidget createKpiWidget(
            String title,
            String value,
            VaadinIcon icon,
            String color
    ) {
        DashboardWidget widget = new DashboardWidget(title);

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(false);
        layout.getStyle()
                .set("text-align", "center")
                .set("border-left", "4px solid " + color);

        Icon i = icon.create();
        i.setSize("36px");
        i.getStyle().set("color", color);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(
                LumoUtility.FontSize.XLARGE,
                LumoUtility.FontWeight.BOLD
        );
        valueSpan.getStyle().set("color", color);

        layout.add(i, valueSpan);

        widget.setContent(layout);
        widget.addClassNames(LumoUtility.BoxShadow.SMALL);

        return widget;
    }

    private Component createRecentBugsGrid() {
        Grid<Bug> grid = new Grid<>(Bug.class, false);
        grid.setHeightFull();

        grid.addColumn(Bug::getTitle)
                .setHeader("Title")
                .setAutoWidth(true);

        grid.addColumn(b -> {
            String severity = b.getSeverity().name();
            String color = switch(b.getSeverity()) {
                case CRITICAL -> "#e74c3c";
                case HIGH -> "#e67e22";
                case MEDIUM -> "#f39c12";
                case LOW -> "#2ecc71";
            };
            Span span = new Span(severity);
            span.getStyle().set("color", color).set("font-weight", "600");
            return span;
        })
                .setHeader("Severity")
                .setWidth("100px");

        grid.addColumn(b -> {
            String status = b.getStatus().name();
            String color = switch(b.getStatus()) {
                case OPEN -> "#e74c3c";
                case IN_PROGRESS -> "#f39c12";
                case TESTING -> "#3498db";
                case DONE -> "#2ecc71";
            };
            Span span = new Span(status);
            span.getStyle().set("color", color).set("font-weight", "600");
            return span;
        })
                .setHeader("Status")
                .setWidth("120px");

        grid.addColumn(b -> b.getReporterName() != null ? b.getReporterName() : (b.getReporter() != null ? b.getReporter().getUsername() : "Unknown"))
                .setHeader("Reporter")
                .setAutoWidth(true);

        grid.setItems(presenter.getRecentBugs());
        grid.setAllRowsVisible(true);

        return grid;
    }

    private Chart createStatusChart() {
        Chart chart = new Chart(ChartType.PIE);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Distribution by Status");

        DataSeries series = new DataSeries();
        Map<BugStatus, Long> data = presenter.getBugsByStatus();

        data.forEach((status, count) -> {
            DataSeriesItem item = new DataSeriesItem(status.name(), count);
            series.add(item);
        });

        conf.setSeries(series);
        return chart;
    }

    private Chart createSeverityChart() {
        Chart chart = new Chart(ChartType.COLUMN);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Bugs by Severity Level");

        XAxis xAxis = new XAxis();
        xAxis.setCategories("LOW", "MEDIUM", "HIGH", "CRITICAL");
        conf.addxAxis(xAxis);

        ListSeries series = new ListSeries("Count");
        Map<Severity, Long> data = presenter.getBugsBySeverity();

        series.addData(data.getOrDefault(Severity.LOW, 0L));
        series.addData(data.getOrDefault(Severity.MEDIUM, 0L));
        series.addData(data.getOrDefault(Severity.HIGH, 0L));
        series.addData(data.getOrDefault(Severity.CRITICAL, 0L));

        conf.addSeries(series);

        return chart;
    }

    private Chart createWorkloadChart() {
        Chart chart = new Chart(ChartType.BAR);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Developer Workload (Active Assignments)");

        Map<String, Long> workload = presenter.getDeveloperWorkload();

        if (workload.isEmpty()) {
            XAxis xAxis = new XAxis();
            xAxis.setCategories("No Data");
            conf.addxAxis(xAxis);
            ListSeries series = new ListSeries("Tasks", 0);
            conf.addSeries(series);
            return chart;
        }

        XAxis xAxis = new XAxis();
        xAxis.setCategories(workload.keySet().toArray(new String[0]));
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
        conf.setTitle("Weekly Bug Activity");

        XAxis xAxis = new XAxis();
        xAxis.setCategories("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");
        conf.addxAxis(xAxis);

        // Created bugs trend
        ListSeries createdSeries = new ListSeries("Created", 5, 7, 6, 9, 8, 4, 3);

        // Resolved bugs trend
        ListSeries resolvedSeries = new ListSeries("Resolved", 2, 3, 4, 5, 6, 3, 2);

        conf.addSeries(createdSeries);
        conf.addSeries(resolvedSeries);

        return chart;
    }
}