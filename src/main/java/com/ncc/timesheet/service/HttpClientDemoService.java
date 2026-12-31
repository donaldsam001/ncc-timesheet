package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.response.ExternalPostResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HttpClientDemoService {
    RestTemplate restTemplate;
    WebClient webClient;
    RestClient restClient;

    public ExternalPostResponse getPostWithResTemplate(Long id){
        try {
            return restTemplate.getForObject(
                    "/posts/{id}",
                    ExternalPostResponse.class,
                    id
            );
        } catch (RestClientResponseException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "External API returned " + e.getStatusCode(),
                    e
            );
        } catch (ResourceAccessException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Cannot connect to external API",
                    e
            );
        }
    }

    public Mono<ExternalPostResponse> getPostWithWebClient(Long id){
        return webClient.get()
                .uri("/posts/{id}", id)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        response-> response.createException()
                                .map(ex-> new ResponseStatusException(
                                        HttpStatus.BAD_GATEWAY,
                                        "External API returned" + response.statusCode(),
                                        ex
                                ) )
                )
                .bodyToMono(ExternalPostResponse.class)
                .timeout(Duration.ofSeconds(30))
                .onErrorMap(
                        WebClientRequestException.class,
                        ex->new ResponseStatusException(
                                HttpStatus.GATEWAY_TIMEOUT,
                                "External API request timeout",
                                ex
                        )
                );
    }

    public ExternalPostResponse getPostWithRestClient(Long id){
        try {
            return restClient.get()
                    .uri("/posts/{id}", id)
                    .retrieve()
                    .body(ExternalPostResponse.class);
        } catch (RestClientResponseException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "External API returned " + e.getStatusCode(),
                    e
            );
        } catch (ResourceAccessException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Cannot connect to external API",
                    e
            );
        }
    }
}
