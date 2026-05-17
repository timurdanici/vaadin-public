package com.example.repository;

import com.example.model.Bug;
import com.example.model.BugComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BugCommentRepository extends JpaRepository<BugComment, Long> {
    List<BugComment> findByBug(Bug bug);
}

