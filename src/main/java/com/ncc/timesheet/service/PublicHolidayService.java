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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PublicHolidayService {
    PublicHolidayRepository publicHolidayRepository;
    PublicHolidayMapper publicHolidayMapper;

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<PublicHolidayResponse> getPublicHolidays(Integer year, Integer month){
        List<PublicHoliday> holidays;
        if (year == null && month != null) {
            throw new IllegalArgumentException("Year is required when filtering by month");
        }

        if (month != null && (month < 1 || month > 12)) {
            throw new IllegalArgumentException("Invalid month");
        }

        if (year == null) {
            holidays = publicHolidayRepository.findAll(
                    Sort.by(Sort.Direction.ASC, "holidayDate"));
        } else {
            LocalDate periodStart;
            LocalDate periodEnd;

            if (month != null) {
                YearMonth yearMonth = YearMonth.of(year, month);
                periodStart = yearMonth.atDay(1);
                periodEnd = yearMonth.atEndOfMonth();
            } else {
                periodStart = LocalDate.of(year, 1, 1);
                periodEnd = LocalDate.of(year, 12, 31);
            }

            holidays = publicHolidayRepository.findByPeriod(
                    periodStart,
                    periodEnd
            );
        }
        return holidays.stream()
                .map(publicHolidayMapper::toResponse)
                .toList();
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
    public PublicHolidayResponse getPublicHoliday(Long id){
        return publicHolidayMapper.toResponse(findPublicHoliday(id));
    }

    @Transactional(
            propagation = Propagation.REQUIRED,
            rollbackFor = RuntimeException.class)
    public PublicHolidayResponse createPublicHoliday(PublicHolidayCreationRequest request){
        validatePeriod(request.getHolidayDate(), request.getEndDate());

        if (publicHolidayRepository.existsByHolidayDate(request.getHolidayDate()))
            throw new ApplicationException(ErrorCode.PUBLIC_HOLIDAY_EXISTED);

        PublicHoliday holiday = publicHolidayMapper.toEntity(request);
        holiday.setNote(request.getNote().trim());

        return publicHolidayMapper.toResponse(publicHolidayRepository.save(holiday));
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            rollbackFor = Exception.class,
            noRollbackFor = IllegalArgumentException.class
    )
    public PublicHolidayResponse updatePublicHoliday(Long id, PublicHolidayUpdateRequest request){
        validatePeriod(request.getHolidayDate(), request.getEndDate());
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

    private void validatePeriod(LocalDate startDate, LocalDate endDate) {
        if(endDate != null && endDate.isBefore(startDate)){
            throw new IllegalArgumentException("End date must not be before start date");
        }
    }
}
