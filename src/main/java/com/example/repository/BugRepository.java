package com.example.repository;


import com.example.model.Bug;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByStatus(BugStatus bugStatus);

    List<Bug> findByAssigneeId(Long userId);

    @Modifying
    @Query("""
        UPDATE Bug b
        SET b.assignee = :newAssignee
        WHERE b.assignee.id = :userId
    """)
    void reassignAssignee(Long userId, User newAssignee);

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
        SET b.reporterName = (SELECT u.username FROM User u WHERE u.id = b.reporter.id),
            b.reporter = null
        WHERE b.reporter.id = :userId
    """)
    void clearReporterWithName(Long userId);

    long countByStatus(BugStatus status);

    long countBySeverity(Severity severity);

    List<Bug> findTop5ByOrderByCreatedAtDesc();

    List<Bug> findByTeamId(Long teamId);
    List<Bug> findByTeam(Team team);
}
