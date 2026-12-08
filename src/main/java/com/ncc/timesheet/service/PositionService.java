package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.PositionCreationRequest;
import com.ncc.timesheet.dto.request.PositionUpdateRequest;
import com.ncc.timesheet.dto.response.PositionResponse;
import com.ncc.timesheet.entity.Position;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.PositionMapper;
import com.ncc.timesheet.repository.PositionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PositionService {
    PositionRepository positionRepository;
    PositionMapper positionMapper;

    @Transactional(readOnly = true)
    public List<PositionResponse> getPositions(){
        return positionRepository.findAll().stream()
                .map(leaveType -> positionMapper.toPositionResponse(leaveType)).toList();
    }

    @Transactional(readOnly = true)
    public PositionResponse getPosition(Long id) {
        return positionMapper.toPositionResponse(findPosition(id));
    }


    @Transactional
    public PositionResponse createPosition(PositionCreationRequest request){
        if(positionRepository.existsByCodeIgnoreCase(request.getCode()))
            throw new ApplicationException(ErrorCode.POSITION_EXISTED);

        Position position = positionMapper.toPosition(request);

        return positionMapper.toPositionResponse(positionRepository.save(position));
    }

    @Transactional
    public PositionResponse updatePosition(Long id, PositionUpdateRequest request) {
        Position position = findPosition(id);
        String normalizedName = request.getCode().trim();
        if (positionRepository.existsByCodeIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new ApplicationException(ErrorCode.POSITION_EXISTED);
        }

        positionMapper.updateEntity(request, position);
        position.setCode(normalizedName);
        position.setUpdatedAt(LocalDateTime.now());
        return positionMapper.toPositionResponse(positionRepository.save(position));
    }

    public void deletePosition(Long id){
        Position position = findPosition(id);

        positionRepository.delete(position);
    }

    private Position findPosition(Long id) {
        return positionRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.POSITION_NOT_FOUND));
    }
}
