package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.AuthenticationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.AuthenticationResponse;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimNames;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import io.github.cdimascio.dotenv.Dotenv;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
@Service
public class AuthenticationService {
    Dotenv dotenv = Dotenv.load();
    UserRepository userRepository;

    protected long VALID_DURATION = Integer.parseInt(dotenv.get("VALID_DURATION"));
    protected String SIGNER_KEY = dotenv.get("SIGNER_KEY");

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
       PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
       var user = userRepository.findByEmail(request.getEmail())
               .orElseThrow(()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED));

       boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

       if (!authenticated){
            throw new ApplicationException(ErrorCode.UNAUTHENTICATED);
       }

       var token = generateToken(user);
       return AuthenticationResponse.builder()
               .token(token)
               .authenticated(true)
               .build();
   }

   private String generateToken(User user){
       JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS256);

       JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
               .subject(user.getEmail())
               .issuer("nccsoft.vn")
               .issueTime(new Date())
               .expirationTime(new Date(
                       Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
               .jwtID(UUID.randomUUID().toString())
               .build();

       Payload payload = new Payload(jwtClaimsSet.toJSONObject());

       JWSObject jwsObject = new JWSObject(jwsHeader, payload);
       try {
           jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
           return jwsObject.serialize();
       } catch (JOSEException e){
           log.error("Cannot generate token.", e);
           throw new RuntimeException(e);
       }
    }

}
