package com.example.presenter;

import com.example.model.Bug;
import com.example.model.enums.BugStatus;
import com.example.model.enums.Severity;
import com.example.repository.BugRepository;
import com.example.service.BugService;
import com.example.service.DashboardService;
import com.example.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DashboardPresenter {
    private final DashboardService dashboardService;

    public DashboardPresenter(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public long getTotalBugs() {
        return dashboardService.getTotalBugs();
    }

    public long getOpenBugs() {
        return dashboardService.getOpenBugs();
    }

    public long getCriticalBugs() {
        return dashboardService.getCriticalBugs();
    }

    public long getClosedBugs() {
        return dashboardService.getClosedBugs();
    }

    public double getAverageResolutionTime() {
        return dashboardService.getAverageResolutionTime();
    }

    public long getInProgressBugs() {
        return dashboardService.getInProgressBugs();
    }

    public Map<BugStatus, Long> getBugsByStatus() {
        return dashboardService.getBugsByStatus();
    }

    public Map<Severity, Long> getBugsBySeverity() {
        return dashboardService.getBugsBySeverity();
    }

    public Map<String, Long> getDeveloperWorkload() {
        return dashboardService.getDeveloperWorkload();
    }

    public List<Bug> getRecentBugs() {
        return dashboardService.getRecentBugs();
    }

    public Map<String, Integer> getBugsCreatedPerDay() {
        return dashboardService.getBugsCreatedPerDay();
    }

    public Map<String, Integer> getBugsResolvedPerDay() {
        return dashboardService.getBugsResolvedPerDay();
    }

    public long getHighPriorityBugs() {
        return dashboardService.getHighPriorityBugs();
    }

    public double getResolutionRate() {
        return dashboardService.getResolutionRate();
    }
}

