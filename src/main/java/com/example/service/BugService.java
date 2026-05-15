package com.example.service;

import com.example.model.Bug;
import com.example.repository.BugRepository;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BugService {

    private final BugRepository repository;
    private final UserService userService;



    public List<Bug> findAll() {
        return repository.findAll();
    }

    public Bug save(Bug bug) {

        if (bug.getId() == null) {

            if (userService.isManager()) {

                if (bug.getReporter() == null ||
                        bug.getAssignee() == null) {
                    throw new RuntimeException("Manager must select users");
                }

            } else {

                bug.setReporter(
                        userService.getCurrentUser()
                );

                bug.setAssignee(
                        userService.getRandomQA()
                );
            }
        }

        return repository.save(bug);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
