package com.example.kifurushios.controller;

import com.example.kifurushios.dto.AuthResponse;
import com.example.kifurushios.dto.LoginRequest;
import com.example.kifurushios.dto.RegisterRequest;
import com.example.kifurushios.entity.Role;
import com.example.kifurushios.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/agent")

    public ResponseEntity<AuthResponse> registerAgent(@RequestBody RegisterRequest registerRequest){
        //We force the agent to role
        return ResponseEntity.ok(authService.register(registerRequest, Role.AGENT));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<AuthResponse> registerCustomer(@RequestBody RegisterRequest registerRequest){
        return ResponseEntity.ok(authService.register(registerRequest, Role.CUSTOMER));
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(authService.login(loginRequest));
    }


    @PostMapping("/register/courier")
    public ResponseEntity<AuthResponse> registerCourier(@RequestBody RegisterRequest registerRequest){
        return ResponseEntity.ok(authService.register(registerRequest, Role.COURIER));
    }

}
