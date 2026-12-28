package com.ncc.timesheet.repository.projection;

import java.util.Set;

public interface UserClosedProjection {
    Long getId();
    String getFullName();
    String getEmail();
    Set<RoleNameProjection> getRoles();
}
