package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmailSuccess() {
        String email = "test123@test.com";
        String fullName = "Demo employee";
        String password = "Test@123456!";

        // Arrange
        User user = User.builder()
                .email(email)
                .fullName(fullName)
                .build();
        userRepository.save(user);

        // Act
        Optional<User> result = userRepository.findByEmail(email);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(fullName, result.get().getFullName());
    }

    @Test
    void findByEmailWhenNotFound() {
        Optional<User> result = userRepository.findByEmail("missing@gmail.com");

        assertTrue(result.isEmpty());
    }
}
