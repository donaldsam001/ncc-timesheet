package com.ncc.timesheet.service;

import com.ncc.timesheet.repository.RolePermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class PermissionService {
    RoleRepository roleRepository;
    RolePermissionRepository rolePermissionRepository;

    public boolean hasPermission(Authentication authentication, String permissionName){
        if (authentication == null || !authentication.isAuthenticated()) return false;

        String email = authentication.getName();

        return rolePermissionRepository.hasPermission(email, permissionName);
    }
}
