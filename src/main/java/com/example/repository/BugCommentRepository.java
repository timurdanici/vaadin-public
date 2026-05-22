package com.example.repository;

import com.example.model.Bug;
import com.example.model.BugComment;
import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BugCommentRepository extends JpaRepository<BugComment, Long> {

    @Query("SELECT c FROM BugComment c JOIN FETCH c.author WHERE c.bug = :bug")
    List<BugComment> findByBugWithAuthor(Bug bug);

    @Modifying
    @Query("DELETE FROM BugComment b WHERE b.author = :user")
    void deleteByAuthor(@Param("user") User user);
}

