package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.UserLevel;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@ActiveProfiles("test")
class UserRepositoryPaginationTest {
    @Autowired UserRepository users;
    @Autowired EntityManager entityManager;

    @Test
    void derivedAndJpqlQueriesReturnTheSameFilteredPagesAndCounts() {
        User first = save("First Junior", "first-junior@example.test", UserLevel.JUNIOR);
        User second = save("Second Junior", "second-junior@example.test", UserLevel.JUNIOR);
        User third = save("Third Junior", "third-junior@example.test", UserLevel.JUNIOR);
        save("Other Senior", "other-senior@example.test", UserLevel.SENIOR);
        entityManager.flush();
        entityManager.clear();

        List<Function<Pageable, Page<User>>> queries = List.of(
                pageable -> users.findByLevel(UserLevel.JUNIOR, pageable),
                pageable -> users.findPageByLevelJPQL(UserLevel.JUNIOR, pageable)
        );

        for (Function<Pageable, Page<User>> query : queries) {
            Page<User> page0 = query.apply(PageRequest.of(0, 2, Sort.by("id")));
            Page<User> page1 = query.apply(PageRequest.of(1, 2, Sort.by("id")));
            Page<User> page2 = query.apply(PageRequest.of(2, 2, Sort.by("id")));

            assertThat(page0.getContent()).extracting(User::getId)
                    .containsExactly(first.getId(), second.getId());
            assertThat(page1.getContent()).extracting(User::getId)
                    .containsExactly(third.getId());
            assertThat(page2.getContent()).isEmpty();
            assertThat(page0.getTotalElements()).isEqualTo(3);
            assertThat(page1.getTotalElements()).isEqualTo(3);
            assertThat(page2.getTotalElements()).isEqualTo(3);
            assertThat(page0.getTotalPages()).isEqualTo(2);
            assertThat(page0.hasNext()).isTrue();
            assertThat(page1.isLast()).isTrue();
        }
    }

    @Test
    void sliceReturnsTheSameRowsAsPageAndReportsWhetherAnotherSliceExists() {
        User first = save("First Junior", "first-junior@example.test", UserLevel.JUNIOR);
        User second = save("Second Junior", "second-junior@example.test", UserLevel.JUNIOR);
        User third = save("Third Junior", "third-junior@example.test", UserLevel.JUNIOR);
        save("Other Senior", "other-senior@example.test", UserLevel.SENIOR);
        entityManager.flush();
        entityManager.clear();

        Pageable firstRequest = PageRequest.of(0, 2, Sort.by("id"));
        Slice<User> firstSlice = users.findSliceByLevel(UserLevel.JUNIOR, firstRequest);
        Page<User> firstPage = users.findByLevel(UserLevel.JUNIOR, firstRequest);
        Slice<User> secondSlice = users.findSliceByLevel(UserLevel.JUNIOR,
                PageRequest.of(1, 2, Sort.by("id")));
        Slice<User> emptySlice = users.findSliceByLevel(UserLevel.JUNIOR,
                PageRequest.of(2, 2, Sort.by("id")));

        assertThat(firstSlice.getContent()).extracting(User::getId)
                .containsExactly(first.getId(), second.getId());
        assertThat(firstSlice.getContent()).extracting(User::getId)
                .containsExactlyElementsOf(firstPage.getContent().stream().map(User::getId).toList());
        assertThat(firstSlice.hasNext()).isTrue();
        assertThat(secondSlice.getContent()).extracting(User::getId)
                .containsExactly(third.getId());
        assertThat(secondSlice.hasNext()).isFalse();
        assertThat(emptySlice.getContent()).isEmpty();
        assertThat(emptySlice.hasNext()).isFalse();
        assertThat(firstPage.getTotalElements()).isEqualTo(3);
    }

    private User save(String fullName, String email, UserLevel level) {
        return users.save(User.builder()
                .fullName(fullName)
                .email(email)
                .level(level)
                .build());
    }
}
