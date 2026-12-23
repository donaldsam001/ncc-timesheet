package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.PermissionCreationRequest;
import com.ncc.timesheet.dto.request.PermissionUpdateRequest;
import com.ncc.timesheet.dto.response.PermissionResponse;
import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RolePermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class PermissionService {
    RoleRepository roleRepository;
    RolePermissionRepository rolePermissionRepository;
    PermissionRepository permissionRepository;
    ObjectMapper objectMapper;

    public boolean hasPermission(Authentication authentication, String permissionName){
        if (authentication == null || !authentication.isAuthenticated()) return false;

        String email = authentication.getName();

        return rolePermissionRepository.hasPermission(email, permissionName);
    }

    public List<PermissionResponse> getAllPermissions() {
        return permissionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> getCurrentUserPermissions(String email) {
        return rolePermissionRepository
                .findGrantedPermissionsByUserEmail(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PermissionResponse getPermissionById(Long id) {
        Permission permission = findPermissionById(id);
        return toResponse(permission);
    }

    @Transactional
    public PermissionResponse createPermission(PermissionCreationRequest request) {
        String name = request.getName().trim();

        if (permissionRepository.existsByNameIgnoreCase(name)) {
            throw new ApplicationException(ErrorCode.PERMISSION_EXISTED);
        }

        Permission parent = null;

        if (StringUtils.hasText(request.getParentName())) {
            String parentName = request.getParentName().trim();

            if (name.equalsIgnoreCase(parentName)) {
                throw new ApplicationException(
                        ErrorCode.PERMISSION_INVALID_PARENT
                );
            }

            parent = permissionRepository
                    .findByNameIgnoreCase(parentName)
                    .orElseThrow(() ->
                            new ApplicationException(
                                    ErrorCode.PERMISSION_NOT_FOUND
                            )
                    );
        }

        Permission permission = Permission.builder()
                .name(name)
                .displayName(request.getDisplayName())
                .parent(parent)
                .multiTenancySides(request.getMultiTenancySides())
                .isConfiguration(request.getIsConfiguration())
                .build();

        Permission savedPermission =
                permissionRepository.save(permission);

        log.info("Created permission: {}", savedPermission.getName());

        return toResponse(savedPermission);
    }

    public PermissionResponse updatePermission(
            Long id,
            PermissionUpdateRequest request
    ) {
        Permission permission = findPermissionById(id);

        String name = request.getName().trim();

        if (permissionRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ApplicationException(ErrorCode.PERMISSION_EXISTED);
        }

        Permission parent = null;

        if (request.getParentId() != null) {
            parent = findPermissionById(request.getParentId());

            validateParent(permission, parent);
        }

        permission.setName(name);
        permission.setDisplayName(request.getDisplayName());
        permission.setParent(parent);
        permission.setMultiTenancySides(request.getMultiTenancySides());
        permission.setIsConfiguration(request.getIsConfiguration());

        return toResponse(permissionRepository.save(permission));
    }

    public void deletePermission(Long id) {
        Permission permission = findPermissionById(id);

        if (!permission.getChildren().isEmpty()) {
            throw new ApplicationException(ErrorCode.PERMISSION_HAS_CHILDREN);
        }

        permissionRepository.delete(permission);

        log.info("Deleted permission: {}", permission.getName());
    }

    private Permission findPermissionById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() ->
                        new ApplicationException(ErrorCode.PERMISSION_NOT_FOUND)
                );
    }

    private void validateParent(Permission permission, Permission parent) {

        if (permission.getId().equals(parent.getId())) {
            throw new ApplicationException(ErrorCode.PERMISSION_INVALID_PARENT);
        }

        Permission current = parent;

        while (current != null) {
            if (current.getId().equals(permission.getId())) {
                throw new ApplicationException(ErrorCode.PERMISSION_INVALID_PARENT);
            }

            current = current.getParent();
        }
    }

    private PermissionResponse toResponse(Permission permission) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .displayName(permission.getDisplayName())
                .parentId(
                        permission.getParent() != null
                                ? permission.getParent().getId()
                                : null
                )
                .parentName(
                        permission.getParent() != null
                                ? permission.getParent().getName()
                                : null
                )
                .multiTenancySides(permission.getMultiTenancySides())
                .isConfiguration(permission.getIsConfiguration())
                .children(
                        permission.getChildren() == null
                                ? List.of()
                                : permission.getChildren().stream()
                                .map(this::toResponse)
                                .toList()
                )
                .build();
    }
}
