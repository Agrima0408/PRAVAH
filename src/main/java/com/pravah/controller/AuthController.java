package com.pravah.controller;

import com.pravah.dto.LoginRequest;
import com.pravah.dto.LoginResponse;
import com.pravah.dto.RegisterRequest;
import com.pravah.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
     private AuthService authService;
     public AuthController(AuthService authService) {
        this.authService = authService;
     }

     @PostMapping("/register")
    public String registerUser(@RequestBody RegisterRequest request) {
         return authService.register(request);
    }

    @PostMapping("login")
    public LoginResponse login(@RequestBody LoginRequest request) {
         return authService.login(request);
    }

}
