package com.example.service;

import com.example.model.Bug;
import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.BugStatus;
import com.example.repository.BugRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BugService {

    private final BugRepository repository;
    private final UserService userService;

    public BugService(BugRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    public List<Bug> findAll() {
        return repository.findAll();
    }

    public List<Bug> findAllVisibleBugs() {
        User user = userService.getCurrentUser();

        if (userService.isManager()) {
            return repository.findAll();
        } else if (user.getTeam() != null) {
            return repository.findByTeamId(user.getTeam().getId());
        }
        return List.of();
    }

    public List<Bug> findByTeam(Team team) {
        return repository.findByTeam(team);
    }

    public List<Bug> findByUserTeam(User user) {
        if (user.getTeam() == null) {
            return List.of();
        }

        return repository.findByTeam(user.getTeam());
    }

    public Bug save(Bug bug) {
        User currentUser = userService.getCurrentUser();

        if (bug.getId() == null) {

            if (userService.isManager()) {

                if(bug.getTeam() == null) {
                    throw new RuntimeException("Manager must select team");
                }

                if (bug.getReporter() == null ||
                        bug.getAssignee() == null) {
                    throw new RuntimeException("Manager must select users");
                }
                bug.setReporterName(
                        bug.getReporter().getUsername()
                );

            }
            else if (userService.isTeamLead()) {

                bug.setTeam(currentUser.getTeam());

                if (bug.getReporter() == null ||
                        bug.getAssignee() == null) {
                    throw new RuntimeException(
                            "Team lead must select users"
                    );
                }

                bug.setReporterName(
                        bug.getReporter().getUsername()
                );
            } else {

                bug.setReporter(
                        userService.getCurrentUser()
                );
                bug.setReporterName(userService.getCurrentUser().getUsername());

                bug.setAssignee(
                        userService.getRandomQA()
                );

                if (bug.getTeam() == null) {
                    bug.setTeam(currentUser.getTeam());
                }
            }
        }

        return repository.save(bug);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Map<BugStatus, Long> getBugsByStatus() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Bug::getStatus, Collectors.counting()));
    }

    public long getTotalBugs() {
        return repository.count();
    }

    public long getOpenBugs() {
        return repository.findAll().stream()
                .filter(bug -> bug.getStatus() == BugStatus.OPEN)
                .count();
    }

    public List<Bug> getAssignedToUser(User user) {
        return repository.findAll().stream()
                .filter(bug -> bug.getAssignee() != null && bug.getAssignee().equals(user))
                .toList();
    }

    public long getHighSeverityBugs() {
        return repository.findAll().stream()
                .filter(bug -> bug.getSeverity().ordinal() >= 2) // HIGH and CRITICAL
                .count();
    }
}
