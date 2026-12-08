package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.BranchCreationRequest;
import com.ncc.timesheet.dto.request.BranchUpdateRequest;
import com.ncc.timesheet.dto.response.BranchResponse;
import com.ncc.timesheet.entity.Branch;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.BranchMapper;
import com.ncc.timesheet.repository.BranchRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BranchService {
    BranchMapper branchMapper;
    BranchRepository branchRepository;

    public BranchResponse createBranch(BranchCreationRequest request){
        if(branchRepository.existsByCode(request.getCode()))
            throw new ApplicationException(ErrorCode.BRANCH_EXISTED);

        Branch branch = branchMapper.toBranch(request);
        branch.setStatus(CommonStatus.ACTIVE);
        branch.setCreatedAt(LocalDateTime.now());

        return branchMapper.toBranchResponse(branchRepository.save(branch));
    }

    public List<BranchResponse> getBranches(){
        List<Branch> branches = branchRepository.findAll();
        return branches.stream()
                .map(branch -> branchMapper.toBranchResponse(branch))
                .toList();
    }

    public BranchResponse getBranch(Long id){
        Branch branch = findBranch(id);
        return branchMapper.toBranchResponse(branch);
    }

    public BranchResponse updateBranch(Long id, BranchUpdateRequest request){
        Branch branch = findBranch(id);

        if(request.getName() != null ) {
            branch.setName(request.getName());
        }

        if(request.getDisplayName() != null ) {
            branch.setDisplayName(request.getDisplayName());
        }

        if(request.getCode() != null ) {
            branch.setCode(request.getCode());
        }

        if(request.getMorningStart() != null ) {
            branch.setMorningStart(request.getMorningStart());
        }

        if(request.getMorningEnd() != null ) {
            branch.setMorningEnd(request.getMorningEnd());
        }

        if(request.getAfternoonStart() != null ) {
            branch.setAfternoonStart(request.getAfternoonStart());
        }

        if(request.getAfternoonEnd() != null ) {
            branch.setAfternoonEnd(request.getAfternoonEnd());
        }

        branch.setUpdatedAt(LocalDateTime.now());

        return branchMapper.toBranchResponse(branchRepository.save(branch));
    }

    public void deleteBranch(Long id){
        Branch branch = findBranch(id);
        branch.setStatus(CommonStatus.INACTIVE);
        branch.setUpdatedAt(LocalDateTime.now());
        branchRepository.save(branch);

//        branchRepository.delete(branch);
    }

    private Branch findBranch(Long id){
        return branchRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.BRANCH_NOT_FOUND));
    }

}
