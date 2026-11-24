package com.beyza.otopark.dto;

/** Veritabanında GROUP BY ile hesaplanan ham ilçe toplamları (JPQL constructor expression). */
public record DistrictSummary(Long id, String name, Long lotCount, Long emptyCapacity, Long capacity) {}
