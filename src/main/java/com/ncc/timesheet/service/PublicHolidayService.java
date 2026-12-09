package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.PublicHolidayCreationRequest;
import com.ncc.timesheet.dto.request.PublicHolidayUpdateRequest;
import com.ncc.timesheet.dto.response.PublicHolidayResponse;
import com.ncc.timesheet.entity.PublicHoliday;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.PublicHolidayMapper;
import com.ncc.timesheet.repository.PublicHolidayRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PublicHolidayService {
    PublicHolidayRepository publicHolidayRepository;
    PublicHolidayMapper publicHolidayMapper;

    @Transactional
    public PublicHolidayResponse createPublicHoliday(PublicHolidayCreationRequest request){
        if (publicHolidayRepository.existsByHolidayDate(request.getHolidayDate()))
            throw new ApplicationException(ErrorCode.PUBLIC_HOLIDAY_EXISTED);

        PublicHoliday publicHoliday = publicHolidayMapper.toEntity(request);

        return publicHolidayMapper.toResponse(publicHolidayRepository.save(publicHoliday));
    }

    @Transactional
    public PublicHolidayResponse updatePublicHoliday(Long id, PublicHolidayUpdateRequest request){
        PublicHoliday publicHoliday = findPublicHoliday(id);
        LocalDate holiday = request.getHolidayDate();
        if(publicHolidayRepository.existsByHolidayDateAndIdNot(holiday, id)){
            throw new ApplicationException(ErrorCode.PUBLIC_HOLIDAY_EXISTED);
        }
        publicHolidayMapper.updateEntity(request, publicHoliday);
        publicHoliday.setHolidayDate(holiday);

        return publicHolidayMapper.toResponse(publicHolidayRepository.save(publicHoliday));
    }

    private PublicHoliday findPublicHoliday(Long id){
         return publicHolidayRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.PUBLIC_HOLIDAY_NOT_FOUND));
    }

}
