package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.ClientCreationRequest;
import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.ClientResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.Client;
import com.ncc.timesheet.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper( componentModel = "spring")
public interface ClientMapper {
    Client toClient(ClientCreationRequest request);

    ClientResponse toClientResponse(Client cLient);
}
