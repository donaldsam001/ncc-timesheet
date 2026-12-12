package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.PositionCreationRequest;
import com.ncc.timesheet.dto.request.PositionUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.PositionResponse;
import com.ncc.timesheet.service.PositionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/positions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PositionController {
    PositionService positionService;

    @GetMapping
    public ApiResponse<List<PositionResponse>> getPositions(){
        return ApiResponse.<List<PositionResponse>>builder()
                .result(positionService.getPositions())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PositionResponse> getPosition(@PathVariable Long id) {
        return ApiResponse.<PositionResponse>builder()
                .result(positionService.getPosition(id))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PositionResponse> createPosition(@RequestBody @Valid PositionCreationRequest request) {
        return ApiResponse.<PositionResponse>builder()
                .result(positionService.createPosition(request))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PositionResponse> updatePosition(@PathVariable Long id,
                                                          @RequestBody @Valid PositionUpdateRequest request) {
        return ApiResponse.<PositionResponse>builder()
                .result(positionService.updatePosition(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deletePosition(@PathVariable Long id) {
        positionService.deletePosition(id);
        return ApiResponse.<Void>builder()

                .build();
    }
}
