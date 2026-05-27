package com.example.repository;

import com.example.model.Team;
import com.example.model.User;
import com.example.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    List<User> findByRole_Name(UserRole role);

    List<User> findByTeam(Team team);

    List<User> findByTeamAndRole_Name(Team team, UserRole roleName);

}
