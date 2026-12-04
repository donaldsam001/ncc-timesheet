package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.PermissionCreationRequest;
import com.ncc.timesheet.dto.request.RoleCreationRequest;
import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RolePermissionService {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    PermissionService permissionService;

    @Transactional
    public void assignPermissions(
            Role role,
            List<PermissionCreationRequest> requests) {

        // 1. Create or reuse permissions.
        List<Permission> permissions =
                permissionService.createPermission(requests);

        // 2. Get existing assignments.
        Map<Long, RolePermission> existingAssignments =
                role.getRolePermissions()
                        .stream()
                        .filter(rp -> rp.getPermission() != null)
                        .collect(Collectors.toMap(
                                rp -> rp.getPermission().getId(),
                                Function.identity(),
                                (existing, duplicate) -> existing
                        ));

        // 3. Assign permissions.
        Set<Long> processedPermissionIds = new HashSet<>();

        int assignedCount = 0;

        for (Permission permission : permissions) {

            if (!processedPermissionIds.add(permission.getId())) {
                continue;
            }

            RolePermission rolePermission =
                    existingAssignments.get(permission.getId());

            if (rolePermission == null) {

                RolePermission newAssignment =
                        RolePermission.grant(role, permission);

                role.getRolePermissions().add(newAssignment);

                existingAssignments.put(
                        permission.getId(),
                        newAssignment
                );

                assignedCount++;

            } else if (!Boolean.TRUE.equals(
                    rolePermission.getIsGranted())) {

                rolePermission.setIsGranted(true);
                assignedCount++;
            }
        }

        // Role has CascadeType.ALL for rolePermissions.
        roleRepository.save(role);

        log.info(
                "Assigned or enabled {} permissions for role {}",
                assignedCount,
                role.getName()
        );
    }

    public void initializeRole(RoleCreationRequest request) {

        log.info("Initializing role: {}", request.getName());

        // 1. Create or reuse role
        Role role = roleRepository.findByName(request.getName())
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(request.getName())
                                .description(request.getDescription())
                                .build()
                ));

        // 2. Create or reuse permissions
        List<Permission> permissions =
                createOrUpdatePermissions(request.getPermissions());

        // 3. Get existing role-permission assignments
        Map<Long, RolePermission> existingAssignments =
                role.getRolePermissions()
                        .stream()
                        .filter(rp -> rp.getPermission() != null)
                        .collect(Collectors.toMap(
                                rp -> rp.getPermission().getId(),
                                Function.identity(),
                                (existing, duplicate) -> existing
                        ));

        // 4. Assign permissions to role
        int assignedCount = 0;

        Set<Long> processedPermissionIds = new HashSet<>();

        for (Permission permission : permissions) {

            if (!processedPermissionIds.add(permission.getId())) {
                continue;
            }

            RolePermission rolePermission =
                    existingAssignments.get(permission.getId());

            if (rolePermission == null) {

                RolePermission newAssignment =
                        RolePermission.grant(role, permission);

                role.getRolePermissions().add(newAssignment);

                existingAssignments.put(
                        permission.getId(),
                        newAssignment
                );

                assignedCount++;

            } else if (!Boolean.TRUE.equals(
                    rolePermission.getIsGranted())) {

                rolePermission.setIsGranted(true);
                assignedCount++;
            }
        }

        // 5. Save role and assignments
        roleRepository.save(role);

        log.info(
                "Role '{}' initialized successfully. {} permissions assigned or enabled.",
                request.getName(),
                assignedCount
        );
    }

    private List<Permission> createOrUpdatePermissions(
            List<PermissionCreationRequest> requests
    ) {

        Map<String, PermissionCreationRequest> uniqueRequests = new LinkedHashMap<>();

        for (PermissionCreationRequest request : requests) {

            String name = request.getName().trim();

            if (uniqueRequests.putIfAbsent(name, request) != null) {
                throw new IllegalArgumentException(
                        "Duplicate permission name: " + name
                );
            }
        }

        // First pass: create or update permission records.
        Map<String, Permission> permissionMap = new LinkedHashMap<>();

        for (PermissionCreationRequest request : uniqueRequests.values()) {

            String name = request.getName().trim();

            Permission permission = permissionRepository
                    .findByName(name)
                    .orElseGet(Permission::new);

            permission.setName(name);
            permission.setDisplayName(request.getDisplayName());
            permission.setMultiTenancySides(
                    request.getMultiTenancySides()
            );
            permission.setIsConfiguration(
                    request.getIsConfiguration()
            );

            permissionMap.put(name, permission);
        }

        // Second pass: resolve parent relationships.
        for (PermissionCreationRequest request : uniqueRequests.values()) {

            Permission permission =
                    permissionMap.get(request.getName().trim());

            if (request.getParentName() != null
                    && !request.getParentName().isBlank()) {

                String parentName = request.getParentName().trim();

                Permission parent = permissionMap.get(parentName);

                if (parent == null) {
                    parent = permissionRepository.findByName(parentName)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Parent permission not found: "
                                                    + parentName
                                    )
                            );
                }

                if (permission == parent) {
                    throw new IllegalArgumentException(
                            "Permission cannot be its own parent: "
                                    + permission.getName()
                    );
                }

                permission.setParent(parent);

            } else {
                permission.setParent(null);
            }
        }

        return permissionRepository.saveAll(
                permissionMap.values()
        );
    }
}
