package com.example.ui.security;

import com.example.model.User;
import com.example.model.enums.BugStatus;

import java.util.List;

public class BugFormPolicy {

    public boolean canEdit;
    public boolean canDelete;
    public boolean showStatus;
    public boolean teamReadOnly;

    public boolean showReporter;
    public boolean showAssignee;

    public List<User> reporterItems;
    public List<User> assigneeItems;

    public BugStatus defaultStatus;


    public static BugFormPolicy managerPolicy(BugFormContext ctx) {
        BugFormPolicy p = new BugFormPolicy();

        p.canEdit = true;
        p.canDelete = !ctx.isNew;
        p.showStatus = !ctx.isNew;
        p.teamReadOnly = false;

        p.showReporter = true;
        p.showAssignee = true;

        p.reporterItems = ctx.presenter.getAllUsers();
        p.assigneeItems = ctx.presenter.getAllQAUsers();

        p.defaultStatus = BugStatus.OPEN;

        return p;
    }


    public static BugFormPolicy teamLeadPolicy(BugFormContext ctx) {
        BugFormPolicy p = new BugFormPolicy();

        boolean sameTeam =
                ctx.bug != null
                        && ctx.bug.getTeam() != null
                        && ctx.currentUser.getTeam() != null
                        && ctx.bug.getTeam().getId().equals(ctx.currentUser.getTeam().getId());

        p.canEdit = ctx.isNew || sameTeam;
        p.canDelete = sameTeam;

        p.showStatus = !ctx.isNew;
        p.teamReadOnly = true;

        p.showReporter = true;
        p.showAssignee = true;

        p.reporterItems = ctx.presenter.findUsersByTeam(ctx.currentUser.getTeam());
        p.assigneeItems = ctx.presenter.findQAUsersByTeam(ctx.currentUser.getTeam());

        p.defaultStatus = BugStatus.OPEN;

        return p;
    }


    public static BugFormPolicy devPolicy(BugFormContext ctx) {
        BugFormPolicy p = new BugFormPolicy();

        p.canEdit = ctx.isNew;
        p.canDelete = false;

        p.showStatus = false;
        p.teamReadOnly = true;

        p.showReporter = false;
        p.showAssignee = false;

        if (ctx.currentUser.getTeam() != null) {
            p.reporterItems = List.of();
            p.assigneeItems = List.of();
        }

        p.defaultStatus = BugStatus.OPEN;

        return p;
    }


    public static BugFormPolicy qaPolicy(BugFormContext ctx) {
        BugFormPolicy p = new BugFormPolicy();

        p.canEdit = false;
        p.canDelete = false;

        p.showStatus = true;
        p.teamReadOnly = true;

        p.showReporter = false;
        p.showAssignee = false;

        p.defaultStatus = ctx.isNew ? BugStatus.OPEN : ctx.bug.getStatus();

        return p;
    }
}