package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.UserType;
import com.ncc.timesheet.repository.RoleRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class AbsenceRequestTestDataInitializer implements ApplicationRunner {

    static final String EMPLOYEE_EMAIL = "absence.request.employee@ncc.test";
    static final String PROJECT_MANAGER_EMAIL = "absence.request.pm@ncc.test";
    static final String TEST_PASSWORD = "Password123!";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User projectManager = initUser(
                PROJECT_MANAGER_EMAIL,
                "Absence Request Project Manager",
                "PROJECT_MANAGER"
        );
        User employee = initUser(
                EMPLOYEE_EMAIL,
                "Absence Request Employee",
                "EMPLOYEE"
        );

        if (employee.getTrainer() == null
                || !employee.getTrainer().getId().equals(projectManager.getId())) {
            employee.setTrainer(projectManager);
            userRepository.save(employee);
        }

        log.info("Absence request test users initialized: employee={}, projectManager={}",
                EMPLOYEE_EMAIL, PROJECT_MANAGER_EMAIL);
    }

    private User initUser(String email, String fullName, String roleName) {
        User user = userRepository.findByEmail(email).orElseGet(() ->
                User.builder()
                        .email(email)
                        .fullName(fullName)
                        .passwordHash(passwordEncoder.encode(TEST_PASSWORD))
                        .status(CommonStatus.ACTIVE)
                        .userType(UserType.STAFF)
                        .build()
        );

        user.setStatus(CommonStatus.ACTIVE);
        roleRepository.findByName(roleName).ifPresent(role -> addRole(user, role));
        return userRepository.save(user);
    }

    private void addRole(User user, Role role) {
        if (user.getRoles() == null) {
            user.setRoles(new java.util.HashSet<>());
        }
        user.getRoles().add(role);
    }
}
