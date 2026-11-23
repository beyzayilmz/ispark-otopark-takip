package com.beyza.otopark.dto;

public record AuthResponse(String token, String tokenType, long expiresIn, UserResponse user) {}