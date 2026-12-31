package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.request.UserUpdateRequest;
import com.ncc.timesheet.dto.response.BrieflyUserResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.Role;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.UserMapper;
import com.ncc.timesheet.repository.RoleRepository;
import com.ncc.timesheet.repository.UserRepository;
import com.ncc.timesheet.repository.projection.UserClosedProjection;
import com.ncc.timesheet.repository.projection.UserOpenProjection;
import com.ncc.timesheet.service.util.UserSession;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
@Service
public class UserService {
    // PROTOTYPE SCOPE
    ObjectProvider<UserSession> userSession;

    UserRepository userRepository;
    UserMapper userMapper;
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
    RoleRepository roleRepository;

    public void testPrototypeSCope(){
        UserSession user1 = userSession.getObject(); // CREATE NEW PROTOTYPE
        UserSession user2 = userSession.getObject();

        if (user1 != user2){
            System.out.println("2 user have the difference UserSession");
        }
    }

    @Transactional
    public UserResponse createUser(UserCreationRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new ApplicationException(ErrorCode.USER_EXISTED);
        }

        User user = userMapper.toUser(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        user.setBranch(null);
        user.setPosition(null);
        user.setTrainer(null);
        user.setUserType(null);
        user.setLevel(null);
        user.setStartDate(null);
        user.setLeaveDays(null);
        user.setSalary(null);
        user.setSalaryAt(null);
        user.setAvatarUrl(null);

        // Keep default status ACTIVE
        user.setStatus(CommonStatus.ACTIVE);

        // Default role
        Role employeeRole = roleRepository.findByName("EMPLOYEE").orElseThrow(
                () -> new ApplicationException(ErrorCode.INVALID_ROLE));
        user.setRoles(new HashSet<>(Set.of(employeeRole)));

        return userMapper.toUserResponse(userRepository.save(user));
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request){
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null ){
            if ( !user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())){
                throw new RuntimeException("email existed");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getTrainerId() != null) {
            User trainer = userRepository.findById(request.getTrainerId()).orElseThrow(
                    ()->new ApplicationException(ErrorCode.USER_NOT_EXISTED)
            );
            user.setTrainer(trainer);
        }

        if (request.getSalary() != null) {
            user.setSalary(request.getSalary());
        }

        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        if (request.getLevel() != null) {
            user.setLevel(request.getLevel());
        }

        if (request.getStartDate() != null) {
            user.setStartDate(request.getStartDate());
        }

        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }

    public List<UserResponse> getUsers(){
        List<User> users = userRepository.findAll();
        testPrototypeSCope();

        return users.stream()
                .map(userMapper::toUserResponse) // = .map(user -> userMapper.toUserResponse(user))
                .toList();
    }

    // NATIVE QUERY
    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByNativeQuery(){
        List<User> users = userRepository.nativeQuery();
        testPrototypeSCope();

        return users.stream()
                .map(userMapper::toUserResponse) // = .map(user -> userMapper.toUserResponse(user))
                .toList();
    }

    // CUSTOMIZING RESULT WITH CLASS CONSTRUCTORS
    @Transactional(readOnly = true)
    public List<BrieflyUserResponse> getUsersWithCustomizingResult(){
        Map<Long, BrieflyUserResponse> users = new LinkedHashMap<>();
        for (BrieflyUserResponse row : userRepository.customizingResult()) {
            users.merge(row.getId(), row, (user, next) -> {
                user.getRoles().addAll(next.getRoles());
                return user;
            });
        }
        return List.copyOf(users.values());
    }

    @Transactional(readOnly = true)
    public List<UserClosedProjection> closedProjections(String fullName){
        return userRepository.findByFullNameContainingIgnoreCase(fullName);
    }

    @Transactional(readOnly = true)
    public List<UserOpenProjection> openProjections(UserLevel level){
        return userRepository.findByLevel(level);
    }

    // SORT
    @Transactional(readOnly = true)
    public List<UserResponse> testSorting(UserLevel level){
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName")
                .and(Sort.by("id"));
        List<User> users = userRepository.findByLevel(level, sort);

        return users.stream()
                .map(user -> userMapper.toUserResponse(user))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> testPageable(UserLevel level, int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return userRepository.findByLevel(level, pageable)
                .map(user -> userMapper.toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public Slice<UserResponse> testSlice(UserLevel level, int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return userRepository.findSliceByLevel(level, pageable)
                .map(userMapper::toUserResponse);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> testJPQL(UserLevel level, int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return userRepository.findPageByLevelJPQL(level, pageable)
                .map(user -> userMapper.toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> testNativeQuery(UserLevel level, int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return userRepository.findPageByLevelNativeQuery(level, pageable)
                .map(user -> userMapper.toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> testCacheQuery(UserLevel level){
        List<User> users = userRepository.findCachedQuery(level);

        return users.stream()
                .map(user -> userMapper.toUserResponse(user))
                .toList();
    }

    public void disableUser(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> new  ApplicationException(ErrorCode.USER_NOT_EXISTED));
        if (user.getStatus() == CommonStatus.INACTIVE) {
            throw new ApplicationException(ErrorCode.USER_IS_INACTIVE);
        }

        user.setStatus(CommonStatus.INACTIVE);
        userRepository.save(user);
        log.info("Disable user " + user.getId());
    }

    public void enableUser(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> new ApplicationException(ErrorCode.USER_NOT_EXISTED));
        if (user.getStatus() == CommonStatus.ACTIVE) {
            throw new RuntimeException("User is active");
        }

        user.setStatus(CommonStatus.ACTIVE);
        userRepository.save(user);
        log.info("Enable user " + user.getId());
    }
}
