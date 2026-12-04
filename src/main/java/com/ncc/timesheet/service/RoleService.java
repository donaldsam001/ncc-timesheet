package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.RoleCreationRequest;
import com.ncc.timesheet.dto.response.RoleResponse;
import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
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

    public RoleResponse createRole(RoleCreationRequest request) {

        if (roleRepository.existsByNameIgnoreCase(
                request.getName().trim())) {
            throw new IllegalArgumentException(
                    "Role already exists");
        }

        Set<Permission> permissions = new HashSet<>();

        if (request.getPermissions() != null
                && !request.getPermissions().isEmpty()) {

            permissions = new HashSet<>(
                    permissionRepository.findAllById(
                            request.getPermissions()));

            if (permissions.size() != request.getPermissions().size()) {
                throw new IllegalArgumentException(
                        "One or more permissions do not exist");
            }
        }

        Role role = Role.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .permissions(permissions)
                .build();

        Role savedRole = roleRepository.save(role);

        return RoleResponse.builder()
                .id(savedRole.getId())
                .name(savedRole.getName())
                .description(savedRole.getDescription())
                .build();
    }




}
