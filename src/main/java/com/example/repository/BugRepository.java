package com.example.repository;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByBugStatus(BugStatus bugStatus);
}
