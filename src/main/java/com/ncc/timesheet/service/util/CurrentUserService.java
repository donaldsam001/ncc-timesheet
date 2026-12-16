package com.ncc.timesheet.service.util;

import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CurrentUserService {
    UserRepository userRepository;

    public User getCurrentuser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(authentication == null || !authentication.isAuthenticated()
            || authentication instanceof AnonymousAuthenticationToken){
            throw new ApplicationException(ErrorCode.UNAUTHENTICATED);
        }
        String email = authentication.getName();

        return userRepository.findByEmail(email).orElseThrow(
                ()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED)
        );
    }
}
