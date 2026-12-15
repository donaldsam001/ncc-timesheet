package com.ncc.timesheet.configuration;

import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.ProjectMember;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import com.ncc.timesheet.entity.enums.UserType;
import com.ncc.timesheet.repository.AbsenceRequestRepository;
import com.ncc.timesheet.repository.ProjectMemberRepository;
import com.ncc.timesheet.repository.ProjectRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class TeamCalendarTestDataInitializer implements ApplicationRunner {

    private static final String ALICE_EMAIL = "team.calendar.alice@ncc.test";
    private static final String BOB_EMAIL = "team.calendar.bob@ncc.test";
    private static final String TIMESHEET_PROJECT_CODE = "TC-DEMO";
    private static final String INTERNAL_PROJECT_CODE = "TC-INTERNAL";

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final AbsenceRequestRepository absenceRequestRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User alice = initUser(ALICE_EMAIL, "Team Calendar Alice");
        User bob = initUser(BOB_EMAIL, "Team Calendar Bob");

        Project timesheetProject = initProject(
                TIMESHEET_PROJECT_CODE,
                "Team Calendar Demo"
        );
        Project internalProject = initProject(
                INTERNAL_PROJECT_CODE,
                "Team Calendar Internal"
        );

        initMember(timesheetProject, alice);
        initMember(timesheetProject, bob);
        initMember(internalProject, alice);

        YearMonth month = YearMonth.now();
        initAbsence(alice, month.atDay(5), RequestType.OFF, AbsenceType.FULL_DAY,
                RequestStatus.APPROVED);
        initAbsence(alice, month.atDay(12), RequestType.REMOTE, AbsenceType.MORNING,
                RequestStatus.PENDING);
        initAbsence(bob, month.atDay(18), RequestType.OFF, AbsenceType.AFTERNOON,
                RequestStatus.APPROVED);

        log.info("Team calendar development data initialized for {}", month);
    }

    private User initUser(String email, String fullName) {
        return userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(User.builder()
                        .email(email)
                        .fullName(fullName)
                        .status(CommonStatus.ACTIVE)
                        .userType(UserType.STAFF)
                        .build())
        );
    }

    private Project initProject(String code, String name) {
        return projectRepository.findByCodeIgnoreCase(code).orElseGet(() ->
                projectRepository.save(Project.builder()
                        .code(code)
                        .name(name)
                        .status(CommonStatus.ACTIVE)
                        .build())
        );
    }

    private void initMember(Project project, User user) {
        if (projectMemberRepository.existsByProjectIdAndUserId(
                project.getId(), user.getId())) {
            return;
        }

        projectMemberRepository.save(ProjectMember.builder()
                .project(project)
                .user(user)
                .isActive(true)
                .build());
    }

    private void initAbsence(
            User user,
            LocalDate date,
            RequestType requestType,
            AbsenceType absenceType,
            RequestStatus status
    ) {
        if (absenceRequestRepository.existsByUser_IdAndAbsenceDateAndRequestType(
                user.getId(), date, requestType)) {
            return;
        }

        absenceRequestRepository.save(AbsenceRequest.builder()
                .user(user)
                .absenceDate(date)
                .requestType(requestType)
                .absenceType(absenceType)
                .status(status)
                .reason("Team calendar development fixture")
                .build());
    }
}
