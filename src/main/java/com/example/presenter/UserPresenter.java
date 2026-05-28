package com.example.presenter;


import com.example.model.Role;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.repository.RoleRepository;
import com.example.repository.TeamRepository;
import com.example.service.TeamService;
import com.example.service.UserService;
import com.example.ui.component.UserForm;
import com.example.ui.view.UsersView;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserPresenter {

    private final UserService userService;
    private final TeamService teamService;
    private final RoleRepository roleRepository;
    private final TeamRepository teamRepository;

    private UsersView view;
    private UserForm form;

    public UserPresenter(UserService userService, TeamService teamService, RoleRepository roleRepository, TeamRepository teamRepository) {
        this.userService = userService;
        this.teamService = teamService;
        this.roleRepository = roleRepository;
        this.teamRepository = teamRepository;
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

    // MVP методы для получения данных
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public List<Team> getAllTeams() {
        return teamService.findAll();
    }

    public List<User> getAvailableUsers(User excludeUser) {
        return userService.findAll().stream()
                .filter(u -> !u.getId().equals(excludeUser.getId()))
                .toList();
    }


}
