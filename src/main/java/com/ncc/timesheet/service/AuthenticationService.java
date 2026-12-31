package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.AuthenticationRequest;
import com.ncc.timesheet.dto.request.IntrospectRequest;
import com.ncc.timesheet.dto.request.RefreshRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.AuthenticationResponse;
import com.ncc.timesheet.dto.response.IntrospectResponse;
import com.ncc.timesheet.entity.*;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.repository.InvalidTokenRepository;
import com.ncc.timesheet.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimNames;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
@Service
public class AuthenticationService {
    Dotenv dotenv = Dotenv.load();
    UserRepository userRepository;
    InvalidTokenRepository invalidTokenRepository;

    // Singleton + Dependency injection
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${jwt.refresh-duration}")
    protected long REFRESH_DURATION;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.signer-key}")
    protected String SIGNER_KEY;

//    protected long REFRESH_DURATION = Integer.parseInt(dotenv.get("REFRESH_DURATION"));
//    protected long VALID_DURATION = Integer.parseInt(dotenv.get("VALID_DURATION"));
//    protected String SIGNER_KEY = dotenv.get("SIGNER_KEY");

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
       var user = userRepository.findByEmail(request.getEmail())
               .orElseThrow(()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED));

       boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

       if (!authenticated){
            throw new ApplicationException(ErrorCode.UNAUTHENTICATED);
       }

       var token = generateToken(user, VALID_DURATION);
       return AuthenticationResponse.builder()
               .token(token)
               .authenticated(true)
               .build();
   }

   public boolean isActiveUser(User user) {
       if (user.getStatus() == CommonStatus.INACTIVE){
           throw new ApplicationException(ErrorCode.USER_IS_INACTIVE);
       }

       return true;
   }

   public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException {
        boolean isValid = true;
        var token = request.getToken();

        try {
            verifyToken(token, false);
        } catch (ApplicationException e){
            isValid = false;
        }

        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
   }

   private SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException{
        JWSVerifier jwsVerifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);
        Date expiryTime;
        if (isRefresh){
            expiryTime = Date.from(
                    signedJWT.getJWTClaimsSet().getIssueTime().toInstant().plus(REFRESH_DURATION, ChronoUnit.SECONDS)
            );
        } else {
            expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        }

        var verified = signedJWT.verify(jwsVerifier);

        // token is wrong and expired
       if ( !(verified && expiryTime.after(new Date()))) throw new ApplicationException(ErrorCode.UNAUTHENTICATED);
       if (invalidTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))
           throw new ApplicationException(ErrorCode.UNAUTHENTICATED);

       return signedJWT;
   }

   public AuthenticationResponse refreshToken(RefreshRequest request)  throws JOSEException, ParseException {
        var signedJWT = verifyToken(request.getToken(), true);

        var jti = signedJWT.getJWTClaimsSet().getJWTID();
        var expireTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        // set current token is invalid token
        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jti)
                .expiryTime(expireTime)
                .build();
        invalidTokenRepository.save(invalidatedToken);

        var email = signedJWT.getJWTClaimsSet().getSubject();
        var user = userRepository.findByEmail(email).orElseThrow(()->
                new ApplicationException(ErrorCode.USER_NOT_EXISTED));
        var token = generateToken(user, REFRESH_DURATION);
        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
   }

   private String generateToken(User user, long expireTime){
        boolean isActive = isActiveUser(user);
        if (!isActive){
            log.info("User is in active.");
            throw new ApplicationException(ErrorCode.USER_IS_INACTIVE);
        }

        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS256);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
               .subject(user.getEmail())
               .issuer("nccsoft.vn")
               .issueTime(new Date())
               .expirationTime(new Date(
                       Instant.now().plus(expireTime, ChronoUnit.SECONDS).toEpochMilli()))
               .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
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

    private String buildScope(User user){
        if(user == null || CollectionUtils.isEmpty(user.getRoles())){
            return "";
        }

        return user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(role-> "ROLE_" + role.getName())
                .distinct()
                .collect(Collectors.joining(" "));
    }

//   private String buildScope(User user){
//        if(user == null || CollectionUtils.isEmpty(user.getRoles())){
//            return "";
//        }
//        Set<String> scopes = new LinkedHashSet<>();
//
//        StringJoiner joiner = new StringJoiner(" ");
//        for(Role role: user.getRoles()){
//            if(role == null) continue;
//
//            // add role
//            scopes.add("ROLE_"+ role.getName());
//
//            // add granted permission
//            if(CollectionUtils.isEmpty(role.getRolePermissions())) continue;
//
//            for (RolePermission rp: role.getRolePermissions()){
//                if (rp == null) continue;
//
//                if(!Boolean.TRUE.equals(rp.getIsGranted())) continue;
//
//                Permission permission = rp.getPermission();
//
//                if(permission == null || !StringUtils.hasText(permission.getName())) continue;
//
//                scopes.add(permission.getName());
//            }
//        }
//        return String.join(" ",scopes);
//   }

}
