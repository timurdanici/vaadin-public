package com.example.repository;

import com.example.model.Task;
import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByBugId(Long bugId);

    //List<Task> findByAssignedToId(Long userId);

   /* @Modifying
    @Query("""
        UPDATE Task t
        SET t.assignedTo = :newAssignee
        WHERE t.assignedTo.id = :userId
    """)
    void reassignAssignedTo(Long userId, User newAssignee);

    @Modifying
    @Query("""
        UPDATE Task t
        SET t.assignedTo = null
        WHERE t.assignedTo.id = :userId
    """)
    void clearAssignedTo(Long userId);*/
}

