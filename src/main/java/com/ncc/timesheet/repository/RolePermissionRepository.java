package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

}
