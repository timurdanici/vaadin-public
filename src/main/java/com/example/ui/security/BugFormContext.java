package com.example.ui.security;

import com.example.model.Bug;
import com.example.model.User;
import com.example.presenter.BugPresenter;

public class BugFormContext {

    public final Bug bug;
    public final User currentUser;
    public final BugPresenter presenter;
    public final boolean isNew;

    public BugFormContext(Bug bug, User currentUser, BugPresenter presenter) {
        this.bug = bug;
        this.currentUser = currentUser;
        this.presenter = presenter;
        this.isNew = (bug == null || bug.getId() == null);
    }
}