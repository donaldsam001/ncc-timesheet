package com.ncc.timesheet.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RestClientConfigTest {

    @Test
    void createsRestClientWithoutAutoConfiguredBuilder() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource(
                    "test", Map.of("external.additional-api", "https://jsonplaceholder.typicode.com")));
            context.register(RestClientConfig.class);
            context.refresh();

            assertNotNull(context.getBean(RestClient.class));
        }
    }
}
