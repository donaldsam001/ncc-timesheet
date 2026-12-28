package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.ProjectMember;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.entity.enums.UserType;
import com.ncc.timesheet.entity.enums.WorkType;
import com.ncc.timesheet.entity.enums.WorkingType;
import com.ncc.timesheet.repository.ProjectMemberRepository;
import com.ncc.timesheet.repository.ProjectRepository;
import com.ncc.timesheet.repository.RoleRepository;
import com.ncc.timesheet.repository.TaskRepository;
import com.ncc.timesheet.repository.TimesheetEntryRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("dev")
@Order(100)
@RequiredArgsConstructor
@Slf4j
public class TimesheetTestDataInitializer implements ApplicationRunner {

    private static final String PROJECT_CODE = "TS-DEMO-02";
    private static final String PROJECT_NAME = "Timesheet Demo02";
    @Value("${mail.employee}")
    private String EMPLOYEE_EMAIL;
    @Value("${mail.project-manager}")
    private String PROJECT_MANAGER_EMAIL;
    private static final String TEST_PASSWORD = "Password123!";
    private static final String JUNIOR_EXAMPLE_EMAIL = "repository.alice@ncc.test";
    private static final String SENIOR_EXAMPLE_EMAIL = "repository.zoe@ncc.test";

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final TimesheetEntryRepository timesheetEntryRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        User projectManager = initUser(PROJECT_MANAGER_EMAIL, "Timesheet Project Manager", "PROJECT_MANAGER", null);
        User employee = initUser(EMPLOYEE_EMAIL, "Timesheet Employee", "EMPLOYEE", UserLevel.JUNIOR);
        initUser(JUNIOR_EXAMPLE_EMAIL, "Alice Repository Employee", "EMPLOYEE", UserLevel.JUNIOR);
        initUser(SENIOR_EXAMPLE_EMAIL, "Zoe Repository Employee", "EMPLOYEE", UserLevel.SENIOR);
        Project project = projectRepository.findByCodeIgnoreCase(PROJECT_CODE)
                .orElseGet(() -> projectRepository.save(Project.builder()
                        .code(PROJECT_CODE)
                        .name(PROJECT_NAME)
                        .status(CommonStatus.ACTIVE)
                        .build()));

        initMember(project, projectManager);
        initMember(project, employee);

        initEntry(employee, project, task("Coding"), LocalDate.now().minusDays(2),
                new BigDecimal("6.50"), "Implemented the timesheet API.");
        initEntry(employee, project, task("Testing"), LocalDate.now().minusDays(1),
                new BigDecimal("2.00"), "Tested timesheet filters.");
        initEntry(employee, project, task("Documenting"), LocalDate.now(),
                new BigDecimal("1.50"), "Documented the timesheet API.");

        log.info("Timesheet development data initialized for employee={} and projectManager={}",
                employee.getEmail(), projectManager.getEmail());
    }

    private User initUser(String email, String fullName, String roleName, UserLevel level) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role must be initialized first: " + roleName));
        User user = userRepository.findByEmail(email).orElseGet(() -> User.builder()
                .email(email)
                .fullName(fullName)
                .passwordHash(passwordEncoder.encode(TEST_PASSWORD))
                .status(CommonStatus.ACTIVE)
                .userType(UserType.STAFF)
                .level(level)
                .build());
        user.setStatus(CommonStatus.ACTIVE);
        if (level != null && user.getLevel() == null) {
            user.setLevel(level);
        }
        user.getRoles().add(role);
        return userRepository.save(user);
    }

    private void initMember(Project project, User user) {
        ProjectMember member = projectMemberRepository
                .findByProjectIdAndUserId(project.getId(), user.getId())
                .orElseGet(() -> ProjectMember.builder()
                        .project(project)
                        .user(user)
                        .workType(WorkType.OFFICIAL)
                        .build());
        member.setIsActive(true);
        projectMemberRepository.save(member);
    }

    private Task task(String name) {
        return taskRepository.findAll().stream()
                .filter(candidate -> candidate.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Task must be initialized first: " + name));
    }

    private void initEntry(User user, Project project, Task task, LocalDate workDate,
                           BigDecimal hours, String note) {
        if (timesheetEntryRepository.existsByUser_IdAndProject_IdAndTask_IdAndWorkDate(
                user.getId(), project.getId(), task.getId(), workDate)) {
            return;
        }

        timesheetEntryRepository.save(TimesheetEntry.builder()
                .user(user)
                .project(project)
                .task(task)
                .workDate(workDate)
                .hours(hours)
                .note(note)
                .workingType(WorkingType.NORMAL_TIME)
                .status(TimesheetStatus.SUBMITTED)
                .submittedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build());
    }
}
