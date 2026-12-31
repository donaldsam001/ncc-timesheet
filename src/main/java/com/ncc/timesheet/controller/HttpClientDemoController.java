package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.ExternalPostResponse;
import com.ncc.timesheet.service.HttpClientDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RequestMapping("/http-client")
@RestController
@RequiredArgsConstructor
public class HttpClientDemoController {
    private final HttpClientDemoService httpClientDemoService;

    @PostMapping("/rest-template/{id}")
    public ApiResponse<ExternalPostResponse> testRestTemplate(@PathVariable Long id){
        return ApiResponse.<ExternalPostResponse>builder()
                .result(httpClientDemoService.getPostWithResTemplate(id))
                .build();
    }

    @PostMapping("/webclient/{id}")
    public Mono<ApiResponse<ExternalPostResponse>> testWebClient(@PathVariable Long id){
        return httpClientDemoService.getPostWithWebClient(id)
                .map(response-> ApiResponse.<ExternalPostResponse>builder()
                        .result(response)
                        .build());
    }

    @PostMapping("/rest-client/{id}")
    public ApiResponse<ExternalPostResponse> testRestClient(@PathVariable Long id){
        return ApiResponse.<ExternalPostResponse>builder()
                .result(httpClientDemoService.getPostWithRestClient(id))
                .build();
    }
}
