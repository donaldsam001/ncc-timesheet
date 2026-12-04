package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.ClientCreationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.ClientResponse;
import com.ncc.timesheet.service.ClientService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/clients")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class ClientController {
    ClientService clientService;

    @PostMapping()
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ClientResponse> createClient(@RequestBody ClientCreationRequest request){
        return  ApiResponse.<ClientResponse>builder()
                .result(clientService.createClient(request))
                .build();
    }

    @GetMapping()
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<ClientResponse>> getClients(){
        return  ApiResponse.<List<ClientResponse>>builder()
                .result(clientService.getClients())
                .build();
    }
}
