package com.example.service;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.repository.BugRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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

    public long getClosedBugs() {
        return bugRepository.countByStatus(BugStatus.DONE);
    }

    public long getInProgressBugs() {
        return bugRepository.countByStatus(BugStatus.IN_PROGRESS);
    }

    public long getHighPriorityBugs() {
        List<Bug> allBugs = bugRepository.findAll();
        return allBugs.stream()
                .filter(bug -> bug.getSeverity() == Severity.CRITICAL || bug.getSeverity() == Severity.HIGH)
                .count();
    }

    public double getAverageResolutionTime() {
        List<Bug> closedBugs = bugRepository.findByStatus(BugStatus.DONE);
        if (closedBugs.isEmpty()) {
            return 0;
        }
        return closedBugs.stream()
                .mapToLong(bug -> {
                    if (bug.getCreatedAt() != null) {
                        return java.time.temporal.ChronoUnit.HOURS.between(
                                bug.getCreatedAt(),
                                LocalDateTime.now()
                        );
                    }
                    return 0;
                })
                .average()
                .orElse(0);
    }

    public double getResolutionRate() {
        long total = getTotalBugs();
        if (total == 0) return 0;
        long closed = getClosedBugs();
        return (closed * 100.0) / total;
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

    public Map<String, Integer> getBugsCreatedPerDay() {
        Map<String, Integer> resultMap = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dayName = date.getDayOfWeek().getDisplayName(
                    java.time.format.TextStyle.SHORT,
                    java.util.Locale.ENGLISH
            );
            resultMap.put(dayName, 0);
        }

        return resultMap;
    }

    public Map<String, Integer> getBugsResolvedPerDay() {
        Map<String, Integer> resultMap = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dayName = date.getDayOfWeek().getDisplayName(
                    java.time.format.TextStyle.SHORT,
                    java.util.Locale.ENGLISH
            );
            resultMap.put(dayName, 0);
        }

        return resultMap;
    }
}
