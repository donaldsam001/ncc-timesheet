package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    List<Permission> findAllByNameIn(Collection<String> names);
    Optional<Permission> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<Permission> findByNameIgnoreCase(String name);

    List<Permission> findAllByParentIsNull();

    List<Permission> findAllByParentId(Long parentId);
}
