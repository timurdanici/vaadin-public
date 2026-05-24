package com.example.presenter;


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

    public void loadUsers(String searchTerm, UserRole roleFilter){
        List<User> users = userService.findAll();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            String lowerSearch = searchTerm.toLowerCase();
            users = users.stream()
                    .filter(u -> u.getUsername() != null && u.getUsername().toLowerCase().contains(lowerSearch))
                    .collect(Collectors.toList());
        }

        if (roleFilter != null) {
            users = users.stream()
                    .filter(u -> u.getRole() != null && u.getRole().getName() == roleFilter)
                    .collect(Collectors.toList());
        }

        view.showUsers(users);
        view.updateStats(userService.findAll());
    }


    public void createNewUser() {
        view.clearSelection();
        form.setUser(new User());
        form.setVisible(true);
    }


    public void saveUser(User user) {
        userService.save(user);
        loadUsers(null, null);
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
            loadUsers(null, null);
            view.clearSelection();
        }
    }

    public void deleteUserWithReassignment(User userToDelete, User newAssignee) {
        if (userToDelete != null && userToDelete.getId() != null && newAssignee != null) {
            userService.deleteWithReassignment(userToDelete, newAssignee);
            loadUsers(null, null);
            view.clearSelection();
        }
    }

    public boolean isManager() {
        return userService.isManager();
    }

}
