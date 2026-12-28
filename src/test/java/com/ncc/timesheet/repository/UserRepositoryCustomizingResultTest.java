package com.ncc.timesheet.repository;

import com.ncc.timesheet.dto.response.BrieflyUserResponse;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.mapper.UserMapperImpl;
import com.ncc.timesheet.service.UserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@Import({UserService.class, UserMapperImpl.class})
class UserRepositoryCustomizingResultTest {
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired EntityManager entityManager;
    @Autowired UserService service;

    @Test
    void returnsEachUserOnceWithAllAssignedRoles() {
        Role admin = roles.save(Role.builder().name("ADMIN_QUERY_TEST").build());
        Role employee = roles.save(Role.builder().name("EMPLOYEE_QUERY_TEST").build());
        User alice = users.save(User.builder()
                .email("alice-query@example.test")
                .fullName("Alice Query")
                .roles(new HashSet<>(Set.of(admin, employee)))
                .build());
        User bob = users.save(User.builder()
                .email("bob-query@example.test")
                .fullName("Bob Query")
                .build());
        entityManager.flush();
        entityManager.clear();

        List<BrieflyUserResponse> rows = users.customizingResult();
        assertThat(rows).filteredOn(user -> user.getId().equals(alice.getId())).hasSize(2);
        assertThat(rows).filteredOn(user -> user.getId().equals(bob.getId())).hasSize(1);

        List<BrieflyUserResponse> result = service.getUsersWithCustomizingResult();

        assertThat(result).extracting(BrieflyUserResponse::getId)
                .containsSubsequence(alice.getId(), bob.getId());
        BrieflyUserResponse aliceResult = result.stream()
                .filter(user -> user.getId().equals(alice.getId())).findFirst().orElseThrow();
        assertThat(aliceResult.getRoles())
                .containsExactly("ADMIN_QUERY_TEST", "EMPLOYEE_QUERY_TEST");
        BrieflyUserResponse bobResult = result.stream()
                .filter(user -> user.getId().equals(bob.getId())).findFirst().orElseThrow();
        assertThat(bobResult.getRoles()).isEmpty();
        assertThat(result).filteredOn(user -> user.getId().equals(alice.getId())).hasSize(1);
    }
}
