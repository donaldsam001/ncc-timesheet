package com.ncc.timesheet.integration;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.mapper.UserMapper;
import com.ncc.timesheet.repository.UserRepository;
import com.ncc.timesheet.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@AutoConfigureMockMvc
@SpringBootTest
public class UserIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createUserSuccess(){
        String email = "test123@test.com";
        String fullName = "Demo employee";
        String password = "Test@123456!";

        UserCreationRequest request = new UserCreationRequest(email, fullName, password);

        UserResponse userResponse = userService.createUser(request);

        assertNotNull(userResponse.getId());
        Optional<User> result = userRepository.findByEmail(email);

        assertTrue(result.isPresent());
    }

    @Test
    void testApiCreateUserSuccess() throws Exception {
        String email = "testApi@test.com";
        String fullName = "Demo employee";
        String password = "Test@123456!";

        UserCreationRequest request = new UserCreationRequest(email, fullName, password);

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        objectMapper.writeValueAsString(request)
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1000))
                .andExpect(jsonPath("$.result.email").value(email));
        assertTrue(userRepository.existsByEmail(email));
    }
}
