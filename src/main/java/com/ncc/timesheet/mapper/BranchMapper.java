package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.BranchCreationRequest;
import com.ncc.timesheet.dto.response.BranchResponse;
import com.ncc.timesheet.entity.Branch;
import org.mapstruct.Mapper;

@Mapper(componentModel = "Spring")
public interface BranchMapper {
    Branch toBranch(BranchCreationRequest request);
    BranchResponse toBranchResponse(Branch branch);
}
