package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Role;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    boolean existsByName(String name);
    Optional<Role> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);

    @EntityGraph(attributePaths = {"permission"})
    Optional<Role> findWithPermissionById(Long id);

    @EntityGraph(attributePaths = {"permission", "user"})
    Optional<Role> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {
            "rolePermissions",
            "rolePermissions.permission"
    })
    Optional<Role> findWithPermissionsById(Long id);
}
