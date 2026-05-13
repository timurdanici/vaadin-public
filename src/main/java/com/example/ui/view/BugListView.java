package com.example.ui.view;

import com.example.model.Bug;
import com.example.presenter.BugPresenter;
import com.example.service.BugService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


@Route("/bugs")
public class BugListView extends VerticalLayout {

    private final Grid<Bug> grid = new Grid<>(Bug.class);

    private final BugForm form;

    private final BugPresenter presenter;

    public BugListView(BugPresenter presenter) {
        addClassName("bug-list-view");
        this.presenter = presenter;
        presenter.setView(this);

        form = new  BugForm(presenter);
        grid.setColumns("title", "severity", "bugStatus");

        grid.asSingleSelect().addValueChangeListener(e -> {
            form.setBug(e.getValue());
        });
        grid.addComponentColumn(item -> {
            ProgressBar progressBar = new ProgressBar();
            progressBar.setValue(item.getProgressPercentage() / 100.0);
            return progressBar;
        }).setHeader("progress");

        add(grid,form);

        presenter.loadBugs();

    }


    public void showBugs(List<Bug> bugs) {
        grid.setItems(bugs);
    }

    public void clearForm() {
        form.setBug(null);
    }
}
