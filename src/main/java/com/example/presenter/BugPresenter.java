package com.example.presenter;



import com.example.model.*;
import com.example.model.enums.UserRole;
import com.example.repository.BugCommentRepository;
import com.example.service.*;
import com.example.ui.component.BugForm;
import com.example.ui.view.BugListView;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@UIScope
public class BugPresenter {

    private final BugService bugService;
    private final UserService userService;
    private final TeamService teamService;
    private final TaskService taskService;
    private final BugCommentService commentService;
    private final CommentPermissionService permissionService;
    private final BugAttachmentService attachmentService;

    private BugListView view;
    private BugForm form;

    public BugPresenter(BugService bugService, UserService userService, TeamService teamService,
                        TaskService taskService, BugCommentService commentService,
                        CommentPermissionService permissionService,
                        BugAttachmentService attachmentService) {
        this.bugService = bugService;
        this.userService = userService;
        this.teamService = teamService;
        this.taskService = taskService;
        this.commentService = commentService;
        this.permissionService = permissionService;
        this.attachmentService = attachmentService;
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
            view.showError("Failed to delete a bug");
        }
    }

    // MVP методы для передачи данных
    public User getCurrentUser() {
        return userService.getCurrentUser();
    }

    public boolean isManager() {
        return userService.isManager();
    }

    public boolean isTeamLead() {
        return userService.isTeamLead();
    }

    public List<User> getAllUsers() {
        return userService.findAll();
    }

    public List<User> getAllQAUsers() {
        return userService.getAllQAUsers();
    }

    public List<User> findUsersByTeam(Team team) {
        return userService.findUsersByTeam(team);
    }

    public List<User> findQAUsersByTeam(Team team) {
        return userService.findQAUsersByTeam(team);
    }

    public List<Team> getAllTeams() {
        return teamService.findAll();
    }

    public boolean hasIncompleteTasks(Long bugId) {
        return taskService.hasIncompleteTasks(bugId);
    }

    public double getTaskProgress(Long bugId) {
        return taskService.getProgressPercentage(bugId);
    }

    // MVP методы для CommentsComponent
    public List<BugComment> getCommentsByBug(Bug bug) {
        return commentService.getCommentsByBug(bug);
    }

    public void addComment(Bug bug, String text) {
        commentService.addComment(bug, text);
    }

    public void updateComment(BugComment comment, String newText) {
        commentService.updateComment(comment, newText);
    }

    public void deleteComment(BugComment comment) {
        commentService.deleteComment(comment);
    }

    public boolean canEditComment(BugComment comment) {
        return permissionService.canEdit(comment);
    }

    public boolean canDeleteComment(BugComment comment) {
        return permissionService.canDelete(comment);
    }

    // MVP методы для TasksComponent
    public List<Task> getTasksForBug(Long bugId) {
        return taskService.getTasksForBug(bugId);
    }

    public Task createTask(String title, Bug bug, User user) {
        return taskService.createTask(title, bug, user);
    }

    public void updateTask(Task task) {
        taskService.updateTask(task);
    }

    public void deleteTask(Long taskId) {
        taskService.deleteTask(taskId);
    }

    public void changeTaskStatus(Long taskId, boolean completed) {
        taskService.changeTaskStatus(taskId, completed);
    }

    // MVP методы для AttachmentsComponent
    public List<BugAttachment> getAttachmentsByBug(Bug bug) {
        return attachmentService.getAttachmentsByBug(bug);
    }

    public void deleteAttachment(Long attachmentId) throws java.io.IOException {
        attachmentService.deleteAttachment(attachmentId);
    }

    public VaadinIcon getFileTypeIcon(String fileType) {
        return attachmentService.getFileTypeIcon(fileType);
    }

    public String formatFileSize(long bytes) {
        return attachmentService.formatFileSize(bytes);
    }

    public BugAttachment uploadAttachment(Bug bug, InputStream fileContent, String fileName, String fileType, long fileSize, String description) throws IOException {
        return attachmentService.uploadAttachment(bug, fileContent, fileName, fileType, fileSize, description);
    }

    public List<BugAttachment> getAttachmentsByBugId(Long bugId){
        return attachmentService.getAttachmentsByBugId(bugId);
    }


    public InputStream getFileContent(BugAttachment attachment) throws IOException {
        return attachmentService.getFileContent(attachment);
    }

    public UserRole getUserRole() {
        return userService.getCurrentUser().getRole().getName();
    }

}
