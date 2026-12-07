package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.ClientCreationRequest;
import com.ncc.timesheet.dto.request.ClientUpdateRequest;
import com.ncc.timesheet.dto.response.ClientResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.Client;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.ClientMapper;
import com.ncc.timesheet.repository.ClientRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientService {
    ClientRepository clientRepository;
    ClientMapper clientMapper;

    public List<ClientResponse> getClients(){
        List<Client> clients = clientRepository.findAll();
        return clients.stream()
                .map(clientMapper::toClientResponse)
                .toList();
    }

    public ClientResponse createClient(ClientCreationRequest request) {
        if(clientRepository.existsByCode(request.getCode())) {
            throw new  ApplicationException(ErrorCode.CLIENT_EXISTED);
        }

        Client client = clientMapper.toClient(request);
        client.setCreatedAt(LocalDateTime.now());

        return clientMapper.toClientResponse(clientRepository.save(client));
    }

    public ClientResponse updateClient(ClientUpdateRequest request) {
        Client client = clientRepository.findByCode(request.getCode()).orElseThrow(
                () -> new ApplicationException(ErrorCode.CLIENT_NOT_FOUND)
        );

        if(request.getCode() != null){
            if (!client.getCode().equalsIgnoreCase(request.getCode())
                && clientRepository.existsByCode(request.getCode())){
                throw new RuntimeException("Code existed");
            }
            client.setCode(request.getCode());
        }

        if (request.getName() != null) {
            client.setName(request.getName());
        }

        if (request.getAddress() != null) {
            client.setName(request.getAddress());
        }
        client.setUpdatedAt(LocalDateTime.now());

        return clientMapper.toClientResponse(clientRepository.save(client));
    }

    public ClientResponse searchClient(String keyword){
        Client client = clientRepository.findByCodeOrNameContainingIgnoreCase(keyword, keyword)
                .orElseThrow(()-> new ApplicationException(ErrorCode.CLIENT_NOT_FOUND));

        return ClientResponse.builder()
                .code(client.getCode())
                .name(client.getName())
                .address(client.getAddress())
                .build();
    }

    public void removeClient(Long id){
        Client client = clientRepository.findById(id).orElseThrow(
                () -> new ApplicationException(ErrorCode.CLIENT_NOT_FOUND)
        );

        if (client.getStatus() != CommonStatus.ACTIVE){
            throw new RuntimeException("Client is inactive");
        }

        client.setStatus(CommonStatus.INACTIVE);
        client.setUpdatedAt(LocalDateTime.now());
        clientRepository.save(client);
        log.info("Disable client " + client.getId());

//        clientRepository.delete(client);
    }
}
