package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.BranchCreationRequest;
import com.ncc.timesheet.dto.request.BranchUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.BranchResponse;
import com.ncc.timesheet.entity.Branch;
import com.ncc.timesheet.service.BranchService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/branches")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BranchController {
    BranchService branchService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BranchResponse> createBranch(@RequestBody @Valid BranchCreationRequest request){
        return ApiResponse.<BranchResponse>builder()
                .result(branchService.createBranch(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<BranchResponse>> getBranches(){
        return ApiResponse.<List<BranchResponse>>builder()
                .result(branchService.getBranches())
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BranchResponse> getBranch(@PathVariable Long id){
        return ApiResponse.<BranchResponse>builder()
                .result(branchService.getBranch(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BranchResponse> updateBranch(@PathVariable Long id,
                                                    @RequestBody @Valid BranchUpdateRequest request){
        return ApiResponse.<BranchResponse>builder()
                .result(branchService.updateBranch(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteBranch(@PathVariable Long id){
        branchService.deleteBranch(id);
        return ApiResponse.<Void>builder()
                .message("Delete branch "+ id)
                .build();
    }

}
