package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.presenter.BugPresenter;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

public class BugForm extends FormLayout {

    private TextField title = new TextField("Title");
    private TextArea description = new TextArea("Description");

    private ComboBox<Severity> severity =
            new ComboBox<>("Severity");

    private ComboBox<BugStatus> status =
            new ComboBox<>("Status");

    private Button save = new Button("Save");
    private Button delete = new Button("Delete");

    private Binder<Bug> binder = new Binder<>(Bug.class);

    private Bug bug;
    private final BugPresenter presenter;

    public BugForm(BugPresenter presenter) {

        this.presenter = presenter;

        severity.setItems(Severity.values());
        status.setItems(BugStatus.values());

        binder.bindInstanceFields(this);

        save.addClickListener(e -> save());
        delete.addClickListener(e ->
                presenter.deleteBug(bug));

        add(title, description, severity, status, save, delete);
    }

    public void setBug(Bug bug) {
        this.bug = bug;
        binder.setBean(bug);
    }

    private void save() {
        presenter.saveBug(bug);
    }
}