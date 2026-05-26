package com.example.service;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.repository.BugRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final BugRepository bugRepository;

    public DashboardService(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    public long getTotalBugs() {
        return bugRepository.count();
    }

    public long getOpenBugs() {
        return bugRepository.countByStatus(BugStatus.OPEN);
    }

    public long getCriticalBugs() {
        return bugRepository.countBySeverity(Severity.CRITICAL);
    }

    public List<Bug> getRecentBugs() {
        return bugRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public Map<BugStatus, Long> getBugsByStatus() {

        return Arrays.stream(BugStatus.values())
                .collect(Collectors.toMap(
                        status -> status,
                        status -> bugRepository.countByStatus(status)
                ));
    }

    public Map<Severity, Long> getBugsBySeverity() {

        return Arrays.stream(Severity.values())
                .collect(Collectors.toMap(
                        severity -> severity,
                        severity -> bugRepository.countBySeverity(severity)
                ));
    }

    public Map<String, Long> getDeveloperWorkload() {

        return bugRepository.findAll()
                .stream()
                .filter(bug -> bug.getAssignee() != null)
                .collect(Collectors.groupingBy(
                        bug -> bug.getAssignee().getUsername(),
                        Collectors.counting()
                ));
    }
}
