package com.ncc.timesheet.repository;

import com.ncc.timesheet.dto.response.BrieflyUserResponse;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.repository.projection.UserClosedProjection;
import com.ncc.timesheet.repository.projection.UserOpenProjection;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findAllByRoles_Id(Long roleId);

    // NATIVE QUERY
    @Query(
            value = """
    SELECT * FROM users
    ORDER BY full_name ASC
    """,
            nativeQuery = true
    )
    List<User> nativeQuery();

    // CUSTOMIZING RESULT WITH CLASS CONSTRUCTORS
    @Query(
            """
    SELECT new com.ncc.timesheet.dto.response.BrieflyUserResponse(
        u.id,
        u.email,
        u.fullName,
        u.createdAt,
        r.name
    )
    FROM User u
    LEFT JOIN u.roles r
    ORDER BY u.fullName ASC, u.id ASC, r.name ASC
        """
    )
    List<BrieflyUserResponse> customizingResult();

    @EntityGraph(attributePaths = "roles")
    List<UserClosedProjection> findByFullNameContainingIgnoreCase(String fullName);

    @EntityGraph(attributePaths = "roles")
    List<UserOpenProjection> findByLevel(UserLevel level);

    // sort
    List<User> findByLevel(UserLevel level, Sort sort);

    Page<User> findByLevel(UserLevel level, Pageable pageable);

    Slice<User> findSliceByLevel(UserLevel level, Pageable pageable);

    @Query(
            value = "SELECT u FROM User u WHERE u.level = :level",
            countQuery = "SELECT COUNT(u) FROM User u WHERE u.level = :level"
    )
    Page<User> findPageByLevelJPQL(@Param("level") UserLevel level, Pageable pageable);

    @Query(
            value = "SELECT u.* FROM User u WHERE u.level = :level",
            countQuery = "SELECT COUNT(*) FROM User u WHERE u.level = :level",
            nativeQuery = true
    )
    Page<User> findPageByLevelNativeQuery(@Param("level") UserLevel level, Pageable pageable);

    @QueryHints({@QueryHint(name = "org.hibernate.cacheable", value="true")})
    @Query("SELECT u FROM User u WHERE u.level = :level")
    List<User> findCachedQuery(@Param("level") UserLevel level);
}
