package com.example.service;


import com.example.model.User;
import com.example.model.enums.UserRole;
import com.example.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final Random random = new Random();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public void delete(User user) {
        userRepository.delete(user);
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow();
    }

    public User getRandomQA(){
        List<User> qas = getAllQAUsers();

        if(qas.isEmpty()){
            throw new RuntimeException("No QA users found");
        }

        return qas.get(random.nextInt(qas.size()));
    }

    public List<User> getAllQAUsers() {
        return userRepository.findByRole_Name(UserRole.QA);
    }

    public List<User> getAllManagerUsers() {
        return userRepository.findByRole_Name(UserRole.MANAGER);
    }

    public List<User> getAllDevUsers() {
        return userRepository.findByRole_Name(UserRole.DEV);
    }

    public boolean isManager() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        //return hasRole("ROLE_MANAGER");
    }


}
