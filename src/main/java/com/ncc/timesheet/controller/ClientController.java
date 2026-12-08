package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.ClientCreationRequest;
import com.ncc.timesheet.dto.request.ClientUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.ClientResponse;
import com.ncc.timesheet.service.ClientService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
    public ApiResponse<ClientResponse> createClient(@RequestBody @Valid ClientCreationRequest request){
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

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ClientResponse> updateClient(
            @PathVariable Long id,
            @RequestBody @Valid ClientUpdateRequest request){
        return  ApiResponse.<ClientResponse>builder()
                .result(clientService.updateClient(request))
                .build();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ClientResponse> searchClient(@RequestParam @NotBlank String keyword){
        return  ApiResponse.<ClientResponse>builder()
                .result(clientService.searchClient(keyword))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<Void> removeClient(@PathVariable Long id){
        clientService.removeClient(id);
        return  ApiResponse.<Void>builder()
                .message("Remove client "+ id)
                .build();
    }

}
