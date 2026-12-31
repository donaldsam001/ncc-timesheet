package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.AbsenceRequestCreationRequest;
import com.ncc.timesheet.dto.request.AbsenceRequestUpdateRequest;
import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import com.ncc.timesheet.event.TemplateEmailRequestedEvent;
import com.ncc.timesheet.mapper.AbsenceRequestMapper;
import com.ncc.timesheet.repository.AbsenceRequestRepository;
import com.ncc.timesheet.repository.LeaveTypeRepository;
import com.ncc.timesheet.repository.UserRepository;
import com.ncc.timesheet.service.util.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AbsenceRequestServiceEventTest {

    private final AbsenceRequestRepository repository = mock(AbsenceRequestRepository.class);
    private final AbsenceRequestMapper mapper = mock(AbsenceRequestMapper.class);
    private final CurrentUserService currentUserService = mock(CurrentUserService.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final AbsenceRequestService service = new AbsenceRequestService(
            repository, mapper, mock(LeaveTypeRepository.class), currentUserService,
            eventPublisher, mock(UserRepository.class));

    @Test
    void creationPublishesManagerNotification() {
        User manager = User.builder().email("manager@ncc.test").build();
        User employee = User.builder().fullName("Employee").trainer(manager).build();
        LocalDate date = LocalDate.now().plusDays(1);
        AbsenceRequestCreationRequest request = AbsenceRequestCreationRequest.builder()
                .absenceDate(date)
                .absenceType(AbsenceType.FULL_DAY)
                .requestType(RequestType.OFF)
                .build();
        when(currentUserService.getCurrentUser()).thenReturn(employee);
        when(mapper.toEntity(request)).thenReturn(AbsenceRequest.builder().build());

        service.createLeaveRequest(request);

        ArgumentCaptor<TemplateEmailRequestedEvent> event = ArgumentCaptor.forClass(TemplateEmailRequestedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertEquals("manager@ncc.test", event.getValue().recipient());
        assertEquals("email/absence-request", event.getValue().template());
        assertEquals("Employee", event.getValue().variables().get("employeeName"));
    }

    @Test
    void reviewPublishesEmployeeNotification() {
        User employee = User.builder().email("employee@ncc.test").build();
        User manager = User.builder().email("manager@ncc.test").fullName("Manager").build();
        AbsenceRequest request = AbsenceRequest.builder()
                .user(employee)
                .absenceDate(LocalDate.now().plusDays(1))
                .absenceType(AbsenceType.FULL_DAY)
                .status(RequestStatus.PENDING)
                .build();
        when(currentUserService.getCurrentUser()).thenReturn(manager);
        when(repository.findById(7L)).thenReturn(Optional.of(request));

        service.updateLeaveRequest(7L, AbsenceRequestUpdateRequest.builder()
                .status(RequestStatus.APPROVED).build());

        ArgumentCaptor<TemplateEmailRequestedEvent> event = ArgumentCaptor.forClass(TemplateEmailRequestedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertEquals("employee@ncc.test", event.getValue().recipient());
        assertEquals("email/absence-response", event.getValue().template());
        assertEquals("email.absence.response.subject", event.getValue().subjectCode());
        assertEquals(RequestStatus.APPROVED, event.getValue().variables().get("requestStatus"));
    }
}
