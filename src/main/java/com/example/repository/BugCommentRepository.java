package com.example.repository;

import com.example.model.Bug;
import com.example.model.BugComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BugCommentRepository extends JpaRepository<BugComment, Long> {

    @Query("SELECT c FROM BugComment c JOIN FETCH c.author WHERE c.bug = :bug")
    List<BugComment> findByBugWithAuthor(Bug bug);
}

