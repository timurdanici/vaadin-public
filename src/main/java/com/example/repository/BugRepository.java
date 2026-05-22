package com.example.repository;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByStatus(BugStatus bugStatus);

    @Modifying
    @Query("""
        UPDATE Bug b
        SET b.assignee = null
        WHERE b.assignee.id = :userId
    """)
    void clearAssignee(Long userId);

    @Modifying
    @Query("""
        UPDATE Bug b
        SET b.reporter = null 
        WHERE b.reporter.id= :userId
        """)
    void clearReporter(Long userId);
}
