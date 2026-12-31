package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.repository.projection.RoleNameProjection;
import com.ncc.timesheet.repository.projection.UserClosedProjection;
import com.ncc.timesheet.repository.projection.UserOpenProjection;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@ActiveProfiles("test")
class UserRepositoryProjectionTest {
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired EntityManager entityManager;

    @Test
    void closedProjectionFiltersByNameAndExposesRoleNames() {
        Role admin = roles.save(Role.builder().name("ADMIN_PROJECTION_TEST").build());
        Role employee = roles.save(Role.builder().name("EMPLOYEE_PROJECTION_TEST").build());
        User alice = users.save(User.builder()
                .fullName("Alice Projection")
                .email("alice-projection@example.test")
                .passwordHash("secret")
                .roles(Set.of(admin, employee))
                .build());
        users.save(User.builder().fullName("Bob Projection").email("bob-projection@example.test").build());
        entityManager.flush();
        entityManager.clear();

        var results = users.findByFullNameContainingIgnoreCase("ALICE");
        entityManager.clear();

        assertThat(results).hasSize(1);
        UserClosedProjection result = results.getFirst();
        assertThat(result.getId()).isEqualTo(alice.getId());
        assertThat(result.getFullName()).isEqualTo("Alice Projection");
        assertThat(result.getEmail()).isEqualTo("alice-projection@example.test");
        assertThat(result.getRoles()).extracting(RoleNameProjection::getName)
                .containsExactlyInAnyOrder("ADMIN_PROJECTION_TEST", "EMPLOYEE_PROJECTION_TEST");
    }

    @Test
    void openProjectionFiltersByLevelAndComputesDisplayInfo() {
        Role admin = roles.save(Role.builder().name("ADMIN_OPEN_PROJECTION_TEST").build());
        users.save(User.builder()
                .fullName("Alice Open")
                .email("alice-open@example.test")
                .level(UserLevel.JUNIOR)
                .roles(Set.of(admin))
                .build());
        users.save(User.builder().fullName("Bob Open").email("bob-open@example.test")
                .level(UserLevel.SENIOR).build());
        entityManager.flush();
        entityManager.clear();

        var results = users.findByLevel(UserLevel.JUNIOR);
        entityManager.clear();

        assertThat(results).hasSize(1);
        UserOpenProjection result = results.getFirst();
        assertThat(result.getLevel()).isEqualTo(UserLevel.JUNIOR);
        assertThat(result.getDisplayInfo()).isEqualTo("Alice Open - alice-open@example.test");
        assertThat(result.getRoles()).extracting(RoleNameProjection::getName)
                .containsExactly("ADMIN_OPEN_PROJECTION_TEST");
    }

    @Test
    void sortedLevelQueryReturnsOnlyMatchingEmployeesInNameOrder() {
        users.save(User.builder().fullName("Zoe Junior").email("zoe-junior@example.test")
                .level(UserLevel.JUNIOR).build());
        users.save(User.builder().fullName("Alice Junior").email("alice-junior@example.test")
                .level(UserLevel.JUNIOR).build());
        users.save(User.builder().fullName("Bob Senior").email("bob-senior@example.test")
                .level(UserLevel.SENIOR).build());
        entityManager.flush();
        entityManager.clear();

        var results = users.findByLevel(UserLevel.JUNIOR, Sort.by("fullName"));

        assertThat(results).extracting(User::getFullName)
                .containsExactly("Alice Junior", "Zoe Junior");
    }
}
