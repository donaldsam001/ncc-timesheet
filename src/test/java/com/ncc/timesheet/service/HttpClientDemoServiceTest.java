package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.response.ExternalPostResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.DefaultUriBuilderFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class HttpClientDemoServiceTest {

    @Test
    void getsPostFromConfiguredApi() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory("https://jsonplaceholder.typicode.com"));
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("https://jsonplaceholder.typicode.com/posts/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"userId\":1,\"id\":1,\"title\":\"Title\",\"body\":\"Body\"}",
                        MediaType.APPLICATION_JSON));

        HttpClientDemoService service = new HttpClientDemoService(
                restTemplate, WebClient.builder().build(), RestClient.create());
        ExternalPostResponse post = service.getPostWithResTemplate(1L);

        assertEquals(1L, post.getId());
        assertEquals("Title", post.getTitle());
        server.verify();
    }

    @Test
    void getsPostWithRestClient() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://jsonplaceholder.typicode.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://jsonplaceholder.typicode.com/posts/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"userId\":1,\"id\":1,\"title\":\"Title\",\"body\":\"Body\"}",
                        MediaType.APPLICATION_JSON));

        HttpClientDemoService service = new HttpClientDemoService(
                new RestTemplate(), WebClient.builder().build(), builder.build());
        ExternalPostResponse post = service.getPostWithRestClient(1L);

        assertEquals(1L, post.getId());
        assertEquals("Title", post.getTitle());
        server.verify();
    }

    @Test
    void reportsRestClientUpstreamFailure() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://jsonplaceholder.typicode.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://jsonplaceholder.typicode.com/posts/999"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        HttpClientDemoService service = new HttpClientDemoService(
                new RestTemplate(), WebClient.builder().build(), builder.build());
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getPostWithRestClient(999L));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
        assertEquals("External API returned 404 NOT_FOUND", exception.getReason());
        server.verify();
    }
}
