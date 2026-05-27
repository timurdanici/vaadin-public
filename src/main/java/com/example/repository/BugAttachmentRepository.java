package com.example.repository;

import com.example.model.Bug;
import com.example.model.BugAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BugAttachmentRepository extends JpaRepository<BugAttachment, Long> {
    List<BugAttachment> findByBugId(Long bugId);
    List<BugAttachment> findByBug(Bug bug);
    void deleteByBugId(Long bugId);
}

