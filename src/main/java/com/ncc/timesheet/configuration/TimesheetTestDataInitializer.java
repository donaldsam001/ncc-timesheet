package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.entity.enums.WorkingType;
import com.ncc.timesheet.repository.ProjectRepository;
import com.ncc.timesheet.repository.TaskRepository;
import com.ncc.timesheet.repository.TimesheetEntryRepository;
import com.ncc.timesheet.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    private static final String ADMIN_EMAIL = Dotenv.load().get("ADMIN_EMAIL");

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TimesheetEntryRepository timesheetEntryRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User user = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseThrow(() -> new IllegalStateException("Admin user must be initialized first"));
        Project project = projectRepository.findByCodeIgnoreCase(PROJECT_CODE)
                .orElseGet(() -> projectRepository.save(Project.builder()
                        .code(PROJECT_CODE)
                        .name(PROJECT_NAME)
                        .status(CommonStatus.ACTIVE)
                        .build()));

        initEntry(user, project, task("Coding"), LocalDate.now().minusDays(2),
                new BigDecimal("6.50"), "Implemented the timesheet API.");
        initEntry(user, project, task("Testing"), LocalDate.now().minusDays(1),
                new BigDecimal("2.00"), "Tested timesheet filters.");
        initEntry(user, project, task("Documenting"), LocalDate.now(),
                new BigDecimal("1.50"), "Documented the timesheet API.");

        log.info("Timesheet development data initialized for {}", user.getEmail());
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
                .workDate(LocalDate.now())
                .workingType(WorkingType.NORMAL_TIME)
                .status(TimesheetStatus.SUBMITTED)
                .submittedAt(LocalDateTime.now().plusMinutes(30))
                .createdAt(LocalDateTime.now())
                .build());
    }
}
