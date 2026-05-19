package com.example.service;

import com.example.model.BugComment;
import com.example.model.User;
import org.springframework.stereotype.Service;

@Service
public class CommentPermissionService {

    private final UserService userService;

    public  CommentPermissionService(UserService userService) {
        this.userService = userService;
    }

    public boolean canEdit(BugComment comment) {
        User user = userService.getCurrentUser();

        boolean isAuthor = comment.getAuthor().getUsername().equals(user.getUsername());
        boolean isManager = userService.isManager();

        return isAuthor || isManager;
    }

    public boolean canDelete(BugComment comment) {
        return canEdit(comment);
    }
}
