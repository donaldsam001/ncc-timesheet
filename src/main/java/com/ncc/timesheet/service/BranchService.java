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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
//@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BranchService {
//    BranchMapper branchMapper;
//    BranchRepository branchRepository;

    // CONSTRUCTOR INJECTION without annotation @RequiredArgsConstructor

    private final BranchMapper branchMapper;
    private final BranchRepository branchRepository;

    public BranchService() {
        this.branchMapper = null;
        this.branchRepository = null;
    }

    // Spring uses this one because of @Autowired
    @Autowired
    public BranchService(BranchMapper branchMapper, BranchRepository branchRepository) {
        this.branchMapper = branchMapper;
        this.branchRepository = branchRepository;
    }

    // FIELD INJECTION: cannot use with final
    // hide dependency
    // hard for unit test
    //
//    @Autowired
//    private BranchMapper branchMapper;
//
//    @Autowired
//    private BranchRepository branchRepository;

    @Transactional
    public BranchResponse createBranch(BranchCreationRequest request){
        if(branchRepository.existsByCode(request.getCode()))
            throw new ApplicationException(ErrorCode.BRANCH_EXISTED);

        Branch branch = branchMapper.toBranch(request);
        branch.setStatus(CommonStatus.ACTIVE);
        Branch savedBranch = branchRepository.save(branch);

        log.info("Entity createdAt: {}", savedBranch.getCreatedAt());
        log.info("Entity updatedAt: {}", savedBranch.getUpdatedAt());

        return branchMapper.toBranchResponse(savedBranch);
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

    @Transactional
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

        Branch savedBranch = branchRepository.save(branch);

        return branchMapper.toBranchResponse(savedBranch);
    }

    @Transactional
    public void deleteBranch(Long id){
        Branch branch = findBranch(id);
        branch.setStatus(CommonStatus.INACTIVE);

        branchRepository.save(branch);

//        branchRepository.delete(branch);
    }

    private Branch findBranch(Long id){
        return branchRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.BRANCH_NOT_FOUND));
    }

}
