package com.mannat.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class BookTokenRequest {

    @NotNull(message = "Booking date is required")
    private LocalDate bookingDate;

    @NotNull(message = "Travel time is required")
    @Min(value = 1, message = "Travel time must be at least 1 minute")
    @Max(value = 300, message = "Travel time cannot exceed 300 minutes")
    private Integer travelTimeMinutes;

    public LocalDate getBookingDate() { return bookingDate; }

    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public Integer getTravelTimeMinutes() {
        return travelTimeMinutes;
    }

    public void setTravelTimeMinutes(Integer travelTimeMinutes) {
        this.travelTimeMinutes = travelTimeMinutes;
    }
}