package com.url.shortener.controller;


import com.url.shortener.dto.LoginRequest;
import com.url.shortener.dto.LoginResponse;
import com.url.shortener.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/api/auth")
public class AuthController {

      private AuthService authService;
      AuthController(AuthService authService){
          this.authService = authService;
      }
      @PostMapping("/login")
      public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest){
           return ResponseEntity.ok(authService.login(loginRequest));
      }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody LoginRequest loginRequest){
        authService.register(loginRequest);
        return ResponseEntity.ok().build();
    }


}
