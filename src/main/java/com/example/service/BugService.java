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

    public List<Bug> findAll() {
        return repository.findAll();
    }

    public Bug save(Bug bug) {
        return repository.save(bug);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
