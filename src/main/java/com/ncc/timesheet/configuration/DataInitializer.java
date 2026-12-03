package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import tools.jackson.databind.ObjectMapper;

import com.ncc.timesheet.entity.Permission;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.repository.PermissionRepository;
import com.ncc.timesheet.repository.RoleRepository;
import tools.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DataInitializer implements ApplicationRunner {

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

        // 1. Load permission JSON
        JsonNode adminNode;

        try (InputStream inputStream =
                     new ClassPathResource("permissions/ADMIN.json").getInputStream()) {

            adminNode = objectMapper.readTree(inputStream);
        }

        List<Permission> permissions = new ArrayList<>();

        // 2. Save permission hierarchy
        for (JsonNode node : adminNode) {
            loadPermission(node, null, permissions);
        }

        // 3. Initialize ADMIN role
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ADMIN")
                                .description("System administrator")
                                .build()
                ));

        // 4. Assign all permissions to ADMIN
        for (Permission permission : permissions) {

            boolean alreadyAssigned = adminRole
                    .getRolePermissions()
                    .stream()
                    .anyMatch(rp ->
                            rp.getPermission().getId()
                                    .equals(permission.getId())
                    );

            if (!alreadyAssigned) {
                adminRole.getRolePermissions().add(
                        RolePermission.grant(adminRole, permission)
                );
            }
        }

        roleRepository.save(adminRole);

        log.info("Permission initialization completed: {} permissions",
                permissions.size());

        log.info("Role initialization completed.");

        initAdminUser();
    }

    private void loadPermission(
            JsonNode node,
            Permission parent,
            List<Permission> permissions
    ) {

        String name = node.path("name").asText();

        // Find existing permission or create a new one
        Permission permission = permissionRepository
                .findByName(name)
                .orElseGet(() -> {
                    Permission newPermission = Permission.builder()
                            .name(name)
                            .displayName(node.path("displayName").asText())
                            .multiTenancySides(
                                    node.path("multiTenancySides").asInt(2)
                            )
                            .isConfiguration(
                                    node.path("isConfiguration").asBoolean(false)
                            )
                            .parent(parent)
                            .build();

                    return permissionRepository.save(newPermission);
                });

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
}