package com.url.shortener.service;

import com.url.shortener.Exception.ApiException;
import com.url.shortener.dto.LoginRequest;
import com.url.shortener.dto.LoginResponse;
import com.url.shortener.models.User;
import com.url.shortener.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository repository;
    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private final Long expirationSeconds;
       AuthService(UserRepository repository , PasswordEncoder passwordEncoder,
                   JwtEncoder jwtEncoder ,  @Value("${security.jwt.expiration-seconds}") Long expirationSeconds){
           this.repository = repository;
           this.passwordEncoder = passwordEncoder;
           this.jwtEncoder = jwtEncoder;
           this.expirationSeconds = expirationSeconds;
       }

       public LoginResponse login(LoginRequest loginRequest){

             boolean userExist = repository.existsByEmail(loginRequest.getEmail());

             if(!userExist){
                 throw new ApiException(HttpStatus.NOT_FOUND , "User Not Registered");
             }

             User user = repository.findByEmail(loginRequest.getEmail());
           if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
               throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
           }
           Instant issuedAt = Instant.now() ;

           JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                   .issuer("Url-Shortener")
                   .issuedAt(issuedAt)
                   .expiresAt(issuedAt.plusSeconds(expirationSeconds))
                   .subject(user.getEmail());

           JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

           String token = jwtEncoder.encode(
                   JwtEncoderParameters.from(header, claims.build())
           ).getTokenValue();


           return new LoginResponse(token , user.getUsername());

       }


       public void register(LoginRequest loginRequest){
            boolean allReadyExist = repository.existsByEmail(loginRequest.getEmail());

            if(allReadyExist) {
                throw new ApiException(HttpStatus.CONFLICT , "User is already registered" );
            }
           User user = new User();

            user.setEmail(loginRequest.getEmail());
            user.setUsername(loginRequest.getUsername());
            String encodedPassword = passwordEncoder.encode(loginRequest.getPassword());

            user.setPassword(encodedPassword);

            repository.save(user);
       }
}
