package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.entity.RolePermissionId;
import com.ncc.timesheet.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
    @Query("""
    SELECT DISTINCT rp.permission
    FROM User u
    JOIN u.roles r
    JOIN r.rolePermissions rp
    WHERE u.email = :email
      AND rp.isGranted = true
    """)
    List<Permission> findGrantedPermissionsByUserEmail(
            @Param("email") String email
    );

    @Query("""
    SELECT CASE WHEN COUNT(rp) > 0 THEN true ELSE false END
    FROM User u
    JOIN u.roles r
    JOIN r.rolePermissions rp
    WHERE u.email = :email
      AND rp.permission.name = :permissionName
      AND rp.isGranted = true
    """)
    boolean hasPermission(@Param("email") String email, @Param("permissionName") String permissionName);
}
