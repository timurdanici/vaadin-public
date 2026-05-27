package com.example.service;


import com.example.model.Bug;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.repository.BugCommentRepository;
import com.example.repository.BugRepository;
import com.example.repository.TaskRepository;
import com.example.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BugCommentRepository bugCommentRepository;
    private final BugRepository bugRepository;
    private final Random random = new Random();

    public UserService(UserRepository userRepository, BugCommentRepository bugCommentRepository, BugRepository bugRepository) {
        this.userRepository = userRepository;
        this.bugCommentRepository = bugCommentRepository;
        this.bugRepository = bugRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public List<Bug> getAssignedBugs(User user) {
        return bugRepository.findByAssigneeId(user.getId());
    }

    @Transactional
    public void delete(User user) {
        bugCommentRepository.deleteByAuthor(user);
        bugRepository.clearAssignee(user.getId());
        bugRepository.clearReporterWithName(user.getId());
        userRepository.delete(user);
    }

    @Transactional
    public void deleteWithReassignment(User userToDelete, User newAssignee) {

        bugRepository.reassignAssignee(userToDelete.getId(), newAssignee);

        bugCommentRepository.deleteByAuthor(userToDelete);

        bugRepository.clearReporterWithName(userToDelete.getId());

        userRepository.delete(userToDelete);
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow();
    }

    public User getRandomQA() {
        List<User> qas = getAllQAUsers();

        if (qas.isEmpty()) {
            throw new RuntimeException("No QA users found");
        }

        return qas.get(random.nextInt(qas.size()));
    }

    public List<User> getAllQAUsers() {
        return userRepository.findByRole_Name(UserRole.QA);
    }

    public List<User> findUsersByTeam(Team team) {
        return userRepository.findByTeam(team);
    }

    public List<User> findQAUsersByTeam(Team team) {
        return userRepository.findByTeamAndRole_Name(team, UserRole.QA);
    }

    public boolean isManager() {
        return hasRole("ROLE_MANAGER");
    }

    public boolean isTeamLead(){
        return hasRole("ROLE_TEAM_LEAD");
    }


    private boolean hasRole(String roleName) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().anyMatch(a -> a.getAuthority().equals(roleName));
    }

    public List<User> getMyTeamMembers() {
        User currentUser = getCurrentUser();
        if (isManager()) return userRepository.findAll();
        return userRepository.findByTeam(currentUser.getTeam());
    }

}
