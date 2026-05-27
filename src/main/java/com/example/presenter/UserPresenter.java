package com.example.presenter;


import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.service.UserService;
import com.example.ui.component.UserForm;
import com.example.ui.view.UsersView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserPresenter {

    private final UserService userService;
    private UsersView view;
    private UserForm form;

    public UserPresenter(UserService userService) {
        this.userService = userService;
    }


    public void setView(UsersView view) {
        this.view = view;
    }

    public void setForm(UserForm form) {
        this.form = form;
    }

    public void loadUsers(String search, UserRole role, Team team) {

        List<User> users = userService.findAll();

        if (search != null && !search.isBlank()) {
            users = users.stream()
                    .filter(u -> u.getUsername().toLowerCase()
                            .contains(search.toLowerCase()))
                    .toList();
        }

        if (role != null) {
            users = users.stream()
                    .filter(u -> u.getRole() != null
                            && u.getRole().getName() == role)
                    .toList();
        }

        if (team != null) {
            users = users.stream()
                    .filter(u -> u.getTeam() != null
                            && u.getTeam().getId().equals(team.getId()))
                    .toList();
        }

        view.showUsers(users);
        view.updateStats(users);
    }



    public void saveUser(User user) {
        userService.save(user);
        loadUsers(null, null, null);
        view.clearSelection();
    }

    public void deleteUser(User user) {
        if (user != null && user.getId() != null) {
            var assignedBugs = userService.getAssignedBugs(user);

            if (!assignedBugs.isEmpty()) {
                form.showReassignDialog(user, assignedBugs.size());
                return;
            }

            userService.delete(user);
            loadUsers(null, null, null);
            view.clearSelection();
        }
    }

    public void deleteUserWithReassignment(User userToDelete, User newAssignee) {
        if (userToDelete != null && userToDelete.getId() != null && newAssignee != null) {
            userService.deleteWithReassignment(userToDelete, newAssignee);
            loadUsers(null, null, null);
            view.clearSelection();
        }
    }

    public boolean isManager() {
        return userService.isManager();
    }

}
