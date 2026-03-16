package com.example.kifurushios.service;

import com.example.kifurushios.config.JwtUtils;
import com.example.kifurushios.dto.AuthResponse;
import com.example.kifurushios.dto.LoginRequest;
import com.example.kifurushios.dto.RegisterRequest;
import com.example.kifurushios.entity.Role;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import com.example.kifurushios.entity.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService  {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;


    public AuthResponse register(RegisterRequest registerRequest, Role forcedRole) {
        // check if user already exists
        if(userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Username is already in use");
        }

        // creat a new User Object
        var user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .phoneNumber(registerRequest.getPhoneNumber())
                .password(passwordEncoder.encode(registerRequest.getPassword())) // Hash the password!
                .role(forcedRole) //Hardcoded by the system
                .build();
        // Save to DB
        userRepository.save(user);

       // Generate Token immediately so they don't have to log in again
        var jwtToken = jwtUtils.generateToken(user);
        return AuthResponse.builder()
                .token(jwtToken)
                .message("User registered successfully as " + forcedRole.name())
                .build();
    }

    public AuthResponse login(LoginRequest loginRequest) {

        // Authenticate the username and password automatically
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword())
        );

        // If step one did not throw an error, find the user in the database
        
        var user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow();

        // Generate the token
        var jwtToken = jwtUtils.generateToken(user);

        String userRole = user.getAuthorities().stream()
                .findFirst()
                .map(item -> item.getAuthority())
                .orElse("ROLE_USER");

        return AuthResponse.builder()
                .token(jwtToken)
                .message("Login Succesful")
                .role(userRole)
                .build();
    }
}
