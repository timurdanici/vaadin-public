package com.example.ui.view;

import com.example.model.Bug;
import com.example.presenter.BugPresenter;
import com.example.ui.component.BugForm;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;


@Route(value = "", layout = MainLayout.class)
@PermitAll
@PageTitle("Bug List")
public class BugListView extends VerticalLayout {

    private final Grid<Bug> grid = new Grid<>(Bug.class);

    private final BugForm form;

    private final BugPresenter presenter;

    public BugListView(BugPresenter presenter) {
        addClassName("bug-list-view");
        this.presenter = presenter;
        presenter.setView(this);

        form = new BugForm(presenter);
        presenter.initForm(form);
        grid.setColumns("title", "severity", "status");

        grid.asSingleSelect().addValueChangeListener(e -> {
            form.setBug(e.getValue());
        });

        grid.addComponentColumn(this::createProgressBar)
                .setHeader("Progress");

        add(grid,form);

        presenter.loadBugs();

    }

    private ProgressBar createProgressBar(Bug bug) {
        ProgressBar bar = new ProgressBar();

        double progress =
                Math.max(0,
                        Math.min(100, bug.getProgressPercentage())) / 100.0;

        bar.setValue(progress);

        return bar;
    }


    public void showBugs(List<Bug> bugs) {
        grid.setItems(bugs);
    }

    public void clearForm() {
        form.setBug(null);
    }
}
