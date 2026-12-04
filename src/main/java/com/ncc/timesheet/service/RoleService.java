package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.RoleCreationRequest;
import com.ncc.timesheet.dto.response.RoleResponse;
import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.io.Serial;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class RoleService {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RolePermissionService rolePermissionService;

    @Transactional()
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll()
                .stream()
                .map(role -> RoleResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .description(role.getDescription())
                        .build())
                .toList();
    }

    @Transactional
    public RoleResponse createRole(RoleCreationRequest request) {

        String roleName = request.getName().trim();

        // 1. Check duplicate role name.
        if (roleRepository.existsByNameIgnoreCase(roleName)) {
            throw new ApplicationException(ErrorCode.ROLE_EXISTED);
        }

        // 2. Create role first to obtain its ID.
        Role role = Role.builder()
                .name(roleName)
                .description(request.getDescription())
                .build();

        Role savedRole = roleRepository.save(role);

        // 3. Assign permissions through RolePermission.
        rolePermissionService.assignPermissions(
                savedRole,
                request.getPermissions()
        );

        // 4. Return response.
        return RoleResponse.builder()
                .id(savedRole.getId())
                .name(savedRole.getName())
                .description(savedRole.getDescription())
                .build();
    }





}
