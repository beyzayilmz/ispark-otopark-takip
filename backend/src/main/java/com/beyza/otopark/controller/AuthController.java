package com.beyza.otopark.controller;

import com.beyza.otopark.dto.AuthResponse;
import com.beyza.otopark.dto.RegisterRequest;
import com.beyza.otopark.dto.UserResponse;
import com.beyza.otopark.dto.LoginRequest;
import com.beyza.otopark.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}
