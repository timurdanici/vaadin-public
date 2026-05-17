package com.example.presenter;

import com.example.model.enums.BugStatus;
import com.example.service.BugService;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DashboardPresenter {

    private final BugService bugService;
    private final UserService userService;

    public long getTotalBugs() {
        return bugService.getTotalBugs();
    }

    public long getOpenBugs() {
        return bugService.getOpenBugs();
    }

    public long getAssignedToMeBugs() {
        return bugService.getAssignedToUser(userService.getCurrentUser()).size();
    }

    public long getHighSeverityBugs() {
        return bugService.getHighSeverityBugs();
    }

    public Map<BugStatus, Long> getBugsByStatus() {
        return bugService.getBugsByStatus();
    }
}

