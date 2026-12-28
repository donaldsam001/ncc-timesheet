package com.ncc.timesheet.repository.projection;

import com.ncc.timesheet.entity.enums.UserLevel;
import org.springframework.beans.factory.annotation.Value;

import java.util.Set;

public interface UserOpenProjection {
    Long getId();
    String getFullName();
    String getEmail();
    Set<RoleNameProjection> getRoles();
    UserLevel getLevel();

    @Value("#{target.fullName + ' - ' + target.email}")
    String getDisplayInfo();
}
