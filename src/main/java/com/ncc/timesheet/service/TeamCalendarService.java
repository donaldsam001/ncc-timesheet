package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.response.TeamCalendarDayResponse;
import com.ncc.timesheet.dto.response.TeamCalendarMonthResponse;
import com.ncc.timesheet.dto.response.AbsenceRequestResponse;
import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.ProjectMember;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import com.ncc.timesheet.repository.AbsenceRequestRepository;
import com.ncc.timesheet.repository.ProjectMemberRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeamCalendarService {
    AbsenceRequestRepository absenceRequestRepository;
    ProjectMemberRepository projectMemberRepository;

    @Transactional(readOnly = true)
    public TeamCalendarMonthResponse getTeamCalendar(
            Integer year, Integer month, String email, RequestStatus status, Long projectId, RequestType type) {

        if (year == null || month == null) {
            throw new IllegalArgumentException("Year and month are required");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid month");
        }

        // 1. Calculate selected month
        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);

        LocalDate endDateExclusive =
                yearMonth.plusMonths(1).atDay(1);

        String emailFilter;
        if (email == null || email.isBlank()) {
            emailFilter = null;
        } else {
            emailFilter = email.trim();
        }

        // 2. Get all requests in this month
        List<AbsenceRequest> requests =
                absenceRequestRepository.findAllForTeamCalendar(
                        startDate,
                        endDateExclusive,
                        emailFilter,
                        status,
                        projectId,
                        type
                );

        // 3. Get unique employee IDs
        List<Long> userIds = requests.stream()
                .map(request -> request.getUser().getId())
                .distinct() // remove duplicate userId
                .toList();

        // 4. Get projects assigned to each employee
        Map<Long, List<String>> projectsByUser = new HashMap<>();

        if (!userIds.isEmpty()) {
            List<ProjectMember> members;

            if(projectId != null){
                members = projectMemberRepository
                        .findAllByUser_IdInAndProject_IdAndIsActiveTrue(userIds, projectId);
            } else {
                members = projectMemberRepository.findAllByUser_IdInAndIsActiveTrue(userIds);
            }

            projectsByUser = members.stream()
                    .collect(Collectors.groupingBy(
                            member -> member.getUser().getId(),
                            Collectors.mapping(
                                    member -> member.getProject().getName(),
                                    Collectors.collectingAndThen(
                                            Collectors.toCollection(() -> new java.util.TreeSet<>()),
                                            names -> names.stream().toList()
                                    )
                            )
                    ));
        }

        // 5. Group requests by date
        Map<LocalDate, List<AbsenceRequestResponse>> requestsByDate = new HashMap<>();

        for (AbsenceRequest request : requests) {
            Long userId = request.getUser().getId();
            List<String> projects =
                    projectsByUser.getOrDefault(userId, List.of());

            AbsenceRequestResponse response = AbsenceRequestResponse.builder()
                            .fullName(request.getUser().getFullName())
                            .projectName(projects)
                            .requestType(request.getRequestType())
                            .offType(request.getAbsenceType())
                            .createdAt(request.getCreatedAt())
                            .lastModifiedAt(request.getUpdatedAt())
                            .build();

            requestsByDate.computeIfAbsent(
                    request.getAbsenceDate(),
                    key -> new ArrayList<>()
            ).add(response);
        }

        // 6. Generate all days of selected month
        List<TeamCalendarDayResponse> days =
                IntStream.rangeClosed(1, yearMonth.lengthOfMonth()).mapToObj(day -> {

                            LocalDate date = yearMonth.atDay(day);

                            List<AbsenceRequestResponse> dailyRequests =
                                    requestsByDate.getOrDefault(date, List.of());

                            return TeamCalendarDayResponse.builder()
                                    .date(date)
                                    .object(dailyRequests)
                                    .build();
                        })
                        .toList();

        // 7. Return calendar
        return TeamCalendarMonthResponse.builder()
                .year(year)
                .month(month)
                .days(days)
                .build();
    }
}
