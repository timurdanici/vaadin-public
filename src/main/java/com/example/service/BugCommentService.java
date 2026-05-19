package com.example.service;

import com.example.model.Bug;
import com.example.model.BugComment;
import com.example.model.User;
import com.example.repository.BugCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BugCommentService {

    private final BugCommentRepository commentRepository;
    private final UserService userService;

    public BugComment addComment(Bug bug, String text) {
        BugComment comment = new BugComment();
        comment.setBug(bug);
        comment.setAuthor(userService.getCurrentUser());
        comment.setText(text);

        return commentRepository.save(comment);
    }

    public void deleteComment(BugComment comment) {

        commentRepository.delete(comment);
    }

    public void updateComment(BugComment comment, String newText) {
        comment.setText(newText);
        commentRepository.save(comment);
    }

    public List<BugComment> getCommentsByBug(Bug bug) {
        return commentRepository.findByBugWithAuthor(bug);
    }

}

