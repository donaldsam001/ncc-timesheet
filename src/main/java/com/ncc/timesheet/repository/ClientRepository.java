package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByCode(String code);
    boolean existsByCode(String code);
    Optional<Client> findByCodeOrNameContainingIgnoreCase(String code, String name);
}
