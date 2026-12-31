package com.pravah.service;

import com.pravah.dto.LoginRequest;
import com.pravah.dto.LoginResponse;
import com.pravah.dto.RegisterRequest;
import com.pravah.exception.InvalidCredentialsException;
import com.pravah.model.Role;
import com.pravah.model.User;
import com.pravah.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;


@Service
public class AuthService {
     private final UserRepository userRepository;
     private final PasswordEncoder passwordEncoder;
     private final JwtService jwtService;

     public AuthService (UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
         this.userRepository=userRepository;
         this.passwordEncoder=passwordEncoder;
         this.jwtService = jwtService;
    }

    public String register(RegisterRequest request){
         if(userRepository.findByEmail(request.getEmail()).isPresent()){
             throw new IllegalArgumentException("Email already exists");
         }
         User user = new User();
         user.setEmail(request.getEmail());
         //hashing pass before saving
         user.setPassword(passwordEncoder.encode(request.getPassword()));
         user.setName(request.getName());
        user.setRole(Role.CITIZEN);
         userRepository.save(user);

         return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request){
         User user = userRepository.findByEmail(request.getEmail())
                 .orElseThrow(()-> new InvalidCredentialsException("Invalid email or password"));

         boolean passwordMatch = passwordEncoder.matches(
                 request.getPassword(),
                 user.getPassword()
         );

         if(!passwordMatch){
             throw new InvalidCredentialsException("Invalid email or password");
         }

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new LoginResponse("Login successful", token);

    }
}
