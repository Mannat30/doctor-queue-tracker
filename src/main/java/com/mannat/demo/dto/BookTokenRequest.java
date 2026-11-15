package com.mannat.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookTokenRequest {

    @NotNull(message = "Travel time is required")
    @Min(value = 1, message = "Travel time must be at least 1 minute")
    @Max(value = 300, message = "Travel time cannot exceed 300 minutes")
    private Integer travelTimeMinutes;

    public Integer getTravelTimeMinutes() {
        return travelTimeMinutes;
    }

    public void setTravelTimeMinutes(Integer travelTimeMinutes) {
        this.travelTimeMinutes = travelTimeMinutes;
    }
}