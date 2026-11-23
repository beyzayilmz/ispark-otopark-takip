package com.beyza.otopark.dto;

import com.beyza.otopark.entity.SubscriptionPlan;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class PlanForm {

    @NotBlank(message = "Paket adı boş olamaz")
    @Size(max = 60, message = "Paket adı en fazla 60 karakter olabilir")
    private String name;

    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir")
    private String description;

    @NotNull(message = "Süre girilmeli")
    @Min(value = 1, message = "Süre en az 1 gün olmalı")
    @Max(value = 3650, message = "Süre en fazla 3650 gün olabilir")
    private Integer durationDays;

    @NotNull(message = "Fiyat girilmeli")
    @DecimalMin(value = "0.00", message = "Fiyat negatif olamaz")
    @Digits(integer = 8, fraction = 2, message = "Fiyat en fazla 2 ondalık basamaklı olabilir")
    private BigDecimal price;

    private boolean active = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public static PlanForm from(SubscriptionPlan plan) {
        PlanForm form = new PlanForm();
        form.setName(plan.getName());
        form.setDescription(plan.getDescription());
        form.setDurationDays(plan.getDurationDays());
        form.setPrice(plan.getPrice());
        form.setActive(Boolean.TRUE.equals(plan.getActive()));
        return form;
    }
}