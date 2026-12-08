package com.beyza.otopark.dto;

import java.time.LocalDateTime;

// Admin "Kullanıcılar" tablosundaki bir satır. Şifre hash'i bilerek dahil edilmedi.
public record AdminUserRow(Long id, String fullName, String email, String phone,
                           String role, LocalDateTime createdAt, long vehicleCount) {}
