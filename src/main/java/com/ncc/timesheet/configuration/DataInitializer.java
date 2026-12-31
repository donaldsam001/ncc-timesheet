package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.*;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.TaskMapper;
import com.ncc.timesheet.repository.*;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import tools.jackson.databind.ObjectMapper;

import tools.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;

@Component
@Order(0)
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DataInitializer implements ApplicationRunner {
    TaskRepository taskRepository;
    LeaveTypeRepository leaveTypeRepository;
    PermissionRepository permissionRepository;
    RoleRepository roleRepository;
    ObjectMapper objectMapper;
    UserRepository userRepository;
    Dotenv dotenv = Dotenv.load();
    String ADMIN_EMAIL = dotenv.get("ADMIN_EMAIL");
    String ADMIN_PASSWORD = dotenv.get("ADMIN_PASSWORD");
    PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        log.info("Starting role and permission initialization...");

        initializeRoles();

        initTasks();

        initLeaveTypes();

        initAdminUser();
    }

    private void initializeRoles() throws IOException {
        initializeRole("ADMIN",
                "System administrator",
                "permissions/ADMIN.json");

        initializeRole("EMPLOYEE",
                "Employee",
                "permissions/EMPLOYEE.json");

        initializeRole("BRANCH_MANAGER",
                "Branch manager",
                "permissions/BRANCH_MANAGER.json");

        initializeRole("HR_MANAGER",
                "Human resources manager",
                "permissions/HR_MANAGER.json");

        initializeRole("PROJECT_MANAGER",
                "Project manager",
                "permissions/PROJECT_MANAGER.json");

        initializeRole("TEAM_LEADER",
                "Team leader",
                "permissions/TEAM_LEADER.json");
        log.info("Role and permission initialization completed.");
    }

    private void initializeRole(String roleName, String description, String resourcePath) throws IOException {
        log.info("Initializing role: {}", roleName);

        // 1. Load permission JSON
        JsonNode root;

        try (InputStream inputStream =
                     new ClassPathResource(resourcePath).getInputStream()) {

            root = objectMapper.readTree(inputStream);
        }

        // 2. Load and save permission hierarchy
        List<Permission> permissions = new ArrayList<>();

        if (root.isArray()) {
            for (JsonNode node : root) {
                loadPermission(node, null, permissions);
            }
        } else if (root.isObject()) {
            loadPermission(root, null, permissions);
        } else {
            throw new IllegalArgumentException(
                    "Invalid permission JSON: " + resourcePath
            );
        }

        // 3. Create role if it does not exist
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(roleName)
                                .description(description)
                                .build()
                ));

        // 4. Find existing role-permission assignments
        Map<Long, RolePermission> existingAssignments =
                role.getRolePermissions()
                        .stream()
                        .filter(rp -> rp.getPermission() != null)
                        .collect(Collectors.toMap(
                                rp -> rp.getPermission().getId(),
                                Function.identity(),
                                (existing, duplicate) -> existing
                        ));

        // 5. Assign permissions to role
        int assignedCount = 0;

        Set<Long> processedPermissionIds = new HashSet<>();

        for (Permission permission : permissions) {

            // Avoid processing duplicate permissions from JSON
            if (!processedPermissionIds.add(permission.getId())) {
                continue;
            }

            RolePermission rolePermission =
                    existingAssignments.get(permission.getId());

            if (rolePermission == null) {

                RolePermission newAssignment =
                        RolePermission.grant(role, permission);

                role.getRolePermissions().add(newAssignment);

                // Update the map to prevent duplicate assignments
                existingAssignments.put(permission.getId(), newAssignment);

                assignedCount++;

            } else if (!Boolean.TRUE.equals(rolePermission.getIsGranted())) {

                rolePermission.setIsGranted(true);
                assignedCount++;
            }
        }

        // 6. Save role and its assignments.
        roleRepository.save(role);

        log.info(
                "Role {} initialized: {} permissions loaded, {} assignments added or enabled",
                roleName,
                permissions.size(),
                assignedCount
        );
    }


    private void loadPermission(
            JsonNode node,
            Permission parent,
            List<Permission> permissions
    ) {

        String name = node.path("name").asText();

        // Find existing permission or create a new one
        Permission permission = permissionRepository.findByName(name)
                .orElseGet(Permission::new);

        permission.setName(name);
        permission.setDisplayName(node.path("displayName").asText());
        permission.setMultiTenancySides(node.path("multiTenancySides").asInt(2));
        permission.setIsConfiguration(node.path("isConfiguration").asBoolean(false));
        permission.setParent(parent);
        permission = permissionRepository.save(permission);

        permissions.add(permission);

        // Load children recursively
        JsonNode children = node.path("childrens");

        if (children.isArray()) {
            for (JsonNode child : children) {
                loadPermission(child, permission, permissions);
            }
        }
    }

    private void initAdminUser(){
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(()-> new IllegalArgumentException("ADMIN role not found"));
        User admin = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseGet(()->{
                    String passwordHash = passwordEncoder.encode(ADMIN_PASSWORD);
                    User user = new User();
                    user.setStatus(CommonStatus.ACTIVE);
                    user.setEmail(ADMIN_EMAIL);
                    user.setPasswordHash(passwordHash);
                    user.setFullName("System Administrator");
                    return user;
                });
        admin.getRoles().add(adminRole);
        userRepository.save(admin);
        log.info("Admin is initialized.");
    }

    private void initTasks(){
        initTask(
                "Coding",
                "Implementing new features, writing code, and maintaining software."
        );

        initTask(
                "Testing",
                "Performing unit testing, integration testing, and bug verification."
        );

        initTask(
                "Project Management",
                "Planning, tracking, and managing project activities and progress."
        );

        initTask(
                "Meeting",
                "Attending team meetings, sprint planning, and project discussions."
        );

        initTask(
                "Documenting",
                "Writing technical documentation, API documentation, and project reports."
        );

        initTask(
                "Code Review",
                "Reviewing source code, identifying issues, and providing feedback."
        );
        log.info("Task initialization completed.");
    }

    private void initTask(String taskName, String description){
        if(taskRepository.existsByNameIgnoreCase(taskName)) {
            log.info("Task already exists, skipping initialization: {}", taskName);
            return;
        }

        Task task = Task.builder()
                .name(taskName)
                .description(description)
                .status(CommonStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        taskRepository.save(task);
        log.info("Initialize task: {}", taskName);
    }

    private void initLeaveTypes() {
        initLeaveType(
                "Normal Leave",
                1,
                "Normal leave."
        );

        initLeaveType(
                "Marriage Leave",
                3,
                "Leave granted to an employee for their own marriage."
        );

        initLeaveType(
                "Maternity Leave - Natural Birth",
                180,
                "Maternity leave for an employee giving birth naturally."
        );

        initLeaveType(
                "Maternity Leave - Cesarean Section",
                180,
                "Maternity leave for an employee giving birth via cesarean section."
        );

        initLeaveType(
                "Maternity Leave - Natural Birth of Twins",
                195,
                "Maternity leave for an employee giving birth to twins naturally."
        );

        initLeaveType(
                "Maternity Leave - Cesarean Section of Twins",
                195,
                "Maternity leave for an employee giving birth to twins via cesarean section."
        );

        initLeaveType(
                "Paternity Leave - Natural Birth",
                5,
                "Leave granted to a male employee when their spouse gives birth naturally."
        );

        initLeaveType(
                "Paternity Leave - Cesarean Section",
                7,
                "Leave granted to a male employee when their spouse gives birth via cesarean section."
        );
    }

    private void initLeaveType(String name, Integer daysAllowed, String description){
        if (leaveTypeRepository.existsByNameIgnoreCase(name)){
            log.info("Leave type already exists, skipping initialization: {}", name);
            return;
        }

        LeaveType leaveType = LeaveType.builder()
                .name(name)
                .daysAllowed(daysAllowed)
                .description(description)
                .status(CommonStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        leaveTypeRepository.save(leaveType);
        log.info("Initialize leave type {}", name);
    }
}
