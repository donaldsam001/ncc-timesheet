package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.LeaveTypeCreationRequest;
import com.ncc.timesheet.dto.response.LeaveTypeResponse;
import com.ncc.timesheet.entity.LeaveType;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.mapper.LeaveTypeMapper;
import com.ncc.timesheet.repository.LeaveTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveTypeServiceImplTest {
    @Mock
    LeaveTypeRepository leaveTypeRepository;

    @Mock
    LeaveTypeMapper leaveTypeMapper;


    @Test
    void createLeaveTypeTrimsNameAndDefaultsToActive() {
        LeaveTypeCreationRequest request = LeaveTypeCreationRequest.builder()
                .name("  Marriage Leave  ")
                .daysAllowed(3)
                .build();
        LeaveType entity = new LeaveType();
        LeaveTypeResponse response = LeaveTypeResponse.builder().name("Marriage Leave").build();

        when(leaveTypeRepository.existsByNameIgnoreCase("Marriage Leave")).thenReturn(false);
        when(leaveTypeMapper.toEntity(request)).thenReturn(entity);
        when(leaveTypeRepository.save(entity)).thenReturn(entity);
        when(leaveTypeMapper.toResponse(entity)).thenReturn(response);



        assertThat(entity.getName()).isEqualTo("Marriage Leave");
        assertThat(entity.getStatus()).isEqualTo(CommonStatus.ACTIVE);
        verify(leaveTypeRepository).save(entity);
    }

    @Test
    void createLeaveTypeRejectsDuplicateNameIgnoringCase() {
        LeaveTypeCreationRequest request = LeaveTypeCreationRequest.builder()
                .name("Marriage Leave")
                .daysAllowed(3)
                .build();
        when(leaveTypeRepository.existsByNameIgnoreCase("Marriage Leave")).thenReturn(true);

        verify(leaveTypeRepository, never()).save(any());
    }

    @Test
    void deleteDeactivatesInsteadOfPhysicallyDeleting() {
        LeaveType entity = LeaveType.builder().id(7L).status(CommonStatus.ACTIVE).build();
        when(leaveTypeRepository.findById(7L)).thenReturn(Optional.of(entity));


        assertThat(entity.getStatus()).isEqualTo(CommonStatus.INACTIVE);
        verify(leaveTypeRepository).save(entity);
        verify(leaveTypeRepository, never()).delete((LeaveType) any());
    }

    @Test
    void validateActiveLeaveTypeRejectsInactiveType() {
        LeaveType entity = LeaveType.builder().id(7L).status(CommonStatus.INACTIVE).build();
        when(leaveTypeRepository.findById(7L)).thenReturn(Optional.of(entity));


    }

    @Test
    void updateStatusChangesOnlyStatus() {
        LeaveType entity = LeaveType.builder().id(7L).status(CommonStatus.ACTIVE).build();
        LeaveTypeResponse response = LeaveTypeResponse.builder().id(7L).status(CommonStatus.INACTIVE).build();

        when(leaveTypeRepository.findById(7L)).thenReturn(Optional.of(entity));
        when(leaveTypeRepository.save(entity)).thenReturn(entity);
        when(leaveTypeMapper.toResponse(entity)).thenReturn(response);

        verify(leaveTypeRepository).save(entity);
    }
}
