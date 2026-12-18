package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    List<User> findAllByRoles_Id(Long roleId);

    Optional<User> findTrainer(Long id);
}
