package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.mapper.UserMapper;
import com.ncc.timesheet.repository.RoleRepository;
import com.ncc.timesheet.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerSuccess(){
        String email = "test123@test.com";
        String fullName = "Demo employee";
        String password = "Test@123456!";

        UserCreationRequest request = new UserCreationRequest(email, fullName, password);
        Role role = new Role();
        role.setName("EMPLOYEE");

        User user = User.builder()
                        .email(request.getEmail())
                        .fullName(request.getFullName())
                        .build();

        UserResponse response = UserResponse.builder()
                        .email(request.getEmail())
                        .fullName(request.getFullName())
                        .build();

        // Arrange
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userMapper.toUser(request)).thenReturn(user);
        when(roleRepository.findByName("EMPLOYEE")).thenReturn(Optional.of(role));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toUserResponse(user)).thenReturn(response);

        // Actually
        UserResponse act = userService.createUser(request);

        // Assert
        assertNotNull(act);
        assertEquals("test123@test.com", act.getEmail());
    }

    @Test
    void registerFailed(){
        String email = "test123@test.com";
        String fullName = "Demo employee";
        String password = "Test@123456!";

        UserCreationRequest request = new UserCreationRequest(email, fullName, password);

        // Arrange
        when(userRepository.existsByEmail(email)).thenReturn(true);

        //
        assertThrows(RuntimeException.class,
                ()-> userService.createUser(request));

        verify(userRepository).existsByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
}
