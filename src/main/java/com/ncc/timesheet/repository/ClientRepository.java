package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Client;
import com.ncc.timesheet.entity.enums.CommonStatus;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByCode(String code);
    boolean existsByCode(String code);
    Optional<Client> findByCodeOrNameContainingIgnoreCase(String code, String name);

    @Query("SELECT c FROM Client c WHERE c.status = :status ORDER BY c.id")
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<Client> findCachedByStatusExample(@Param("status") CommonStatus status);
}
