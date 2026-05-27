package com.example.presenter;


import com.example.model.Bug;
import com.example.model.User;
import com.example.service.BugService;
import com.example.service.TeamService;
import com.example.service.UserService;
import com.example.ui.component.BugForm;
import com.example.ui.view.BugListView;
import org.springframework.stereotype.Component;

import javax.management.Notification;
import java.util.List;

@Component
public class BugPresenter {

    private final BugService bugService;
    private final UserService userService;
    private final TeamService teamService;

    private BugListView view;
    private BugForm form;

    public BugPresenter(BugService bugService, UserService userService, TeamService teamService) {
        this.bugService = bugService;
        this.userService = userService;
        this.teamService = teamService;
    }

    public void setView(BugListView view) {
        this.view = view;
        view.setupNewBugAction(this::createNewBug);
    }

    public void initForm(BugForm form) {
        this.form = form;

        boolean manager = userService.isManager();

        form.configureForRole(
                manager,
                userService.findAll(),
                userService.getAllQAUsers()
        );

        view.setCurrentUser(userService.getCurrentUser());
    }

    public void createNewBug() {
        form.setBug(null);
    }

    public void loadBugs() {

        User currentUser = userService.getCurrentUser();

        List<Bug> bugs;

        if (userService.isManager()) {
            bugs = bugService.findAll();
        } else {
            bugs = bugService.findByUserTeam(currentUser);
        }

        view.showBugs(bugs);

        if (userService.isManager()) {
            view.showTeamFeatures(teamService.findAll());
        }
    }

    public void saveBug(Bug bug) {
        bugService.save(bug);
        loadBugs();
        view.clearForm();
    }

    public void deleteBug(Bug bug) {
        if (bug != null && userService.isManager()) {
            bugService.delete(bug.getId());
            loadBugs();
        } else {
            form.createSaveErrorNotification("Failed to delete a bug").open();
        }
    }



}
