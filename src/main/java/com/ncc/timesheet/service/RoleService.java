package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.RoleCreationRequest;
import com.ncc.timesheet.dto.response.RoleResponse;
import com.ncc.timesheet.dto.response.RoleDetailsResponse;
import com.ncc.timesheet.dto.response.PermissionResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import com.ncc.timesheet.repository.UserRepository;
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
    UserRepository userRepository;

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

    @Transactional
    public RoleDetailsResponse getRoleDetails(Long id) {
        Role role = roleRepository.findWithPermissionsById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.ROLE_NOT_FOUND));

        List<PermissionResponse> permissions = role.getRolePermissions().stream()
                .filter(rolePermission -> Boolean.TRUE.equals(rolePermission.getIsGranted()))
                .map(rolePermission -> toPermissionResponse(rolePermission.getPermission()))
                .toList();

        List<UserResponse> users = userRepository.findAllByRoles_Id(id).stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .status(user.getStatus())
                        .build())
                .toList();

        return RoleDetailsResponse.builder()
                .id(role.getId())
                .code(role.getName())
                .description(role.getDescription())
                .permissions(permissions)
                .users(users)
                .build();
    }

    private PermissionResponse toPermissionResponse(Permission permission) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .displayName(permission.getDisplayName())
                .parentId(permission.getParent() == null ? null : permission.getParent().getId())
                .parentName(permission.getParent() == null ? null : permission.getParent().getName())
                .multiTenancySides(permission.getMultiTenancySides())
                .isConfiguration(permission.getIsConfiguration())
                .children(permission.getChildren() == null ? List.of() : permission.getChildren().stream()
                        .map(this::toPermissionResponse)
                        .toList())
                .build();
    }





}
