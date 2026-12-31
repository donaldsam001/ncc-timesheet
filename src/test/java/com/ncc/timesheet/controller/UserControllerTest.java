package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.service.PermissionService;
import com.ncc.timesheet.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UserControllerTest.MethodSecurityConfiguration.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserController userController;

    @MockitoBean
    private UserService userService;

    @MockitoBean(name = "permissionService")
    private PermissionService permissionService;

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfiguration {
    }

    @BeforeEach
    void authenticateWithDeletePermission() {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("admin@example.com", "unused", "ROLE_ADMIN"));
        when(permissionService.hasPermission(any(), eq("Admin.Users.Delete"))).thenReturn(true);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createUserSuccessfully() throws Exception {
        UserCreationRequest request = new UserCreationRequest(
                "test123@test.com", "Demo employee", "Test@123456!");
        UserResponse response = UserResponse.builder()
                .id(12L)
                .email(request.getEmail())
                .fullName(request.getFullName())
                .build();
        when(userService.createUser(request)).thenReturn(response);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test123@test.com","fullName":"Demo employee","password":"Test@123456!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1000))
                .andExpect(jsonPath("$.result.id").value(12))
                .andExpect(jsonPath("$.result.email").value(request.getEmail()))
                .andExpect(jsonPath("$.result.fullName").value(request.getFullName()));

        verify(userService).createUser(request);
    }

    @Test
    void createUserFailsWhenEmailAlreadyExists() throws Exception {
        UserCreationRequest request = new UserCreationRequest(
                "test123@test.com", "Demo employee", "Test@123456!");
        when(userService.createUser(request))
                .thenThrow(new ApplicationException(ErrorCode.USER_EXISTED));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test123@test.com","fullName":"Demo employee","password":"Test@123456!"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.USER_EXISTED.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.USER_EXISTED.getDescription()));

        verify(userService).createUser(request);
    }

    @Test
    void disableUserSuccessfully() throws Exception {
        mockMvc.perform(delete("/users/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1000))
                .andExpect(jsonPath("$.message").value("Delete user 12"));

        verify(permissionService).hasPermission(any(), eq("Admin.Users.Delete"));
        verify(userService).disableUser(12L);
    }

    @Test
    void disableUserFailsWhenUserDoesNotExist() throws Exception {
        doThrow(new ApplicationException(ErrorCode.USER_NOT_EXISTED))
                .when(userService).disableUser(12L);

        mockMvc.perform(delete("/users/12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.USER_NOT_EXISTED.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.USER_NOT_EXISTED.getDescription()));

        verify(userService).disableUser(12L);
    }

    @Test
    void getUsersFailsWhenUnauthenticated() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken(
                        "key",
                        "anonymous",
                        AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")
                )
        );

        assertThrows(AccessDeniedException.class, ()->userController.getUsers());

        verifyNoInteractions(userService);
    }
}
