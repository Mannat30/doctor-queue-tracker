package com.mannat.demo.dto;

import com.mannat.demo.entity.TokenStatus;
import java.time.LocalDate;

public class TokenResponse {

    private Long id;
    private Integer tokenNumber;
    private LocalDate bookingDate;
    private TokenStatus status;
    private Integer currentlyServing;
    private Integer patientsAhead;
    private Integer estimatedWaitMinutes;

    public TokenResponse(Long id, Integer tokenNumber,
                         LocalDate bookingDate, TokenStatus status,
                         Integer currentlyServing, Integer patientsAhead,
                         Integer estimatedWaitMinutes) {
        this.id = id;
        this.tokenNumber = tokenNumber;
        this.bookingDate = bookingDate;
        this.status = status;
        this.currentlyServing = currentlyServing;
        this.patientsAhead = patientsAhead;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    public Long getId() { return id; }
    public Integer getTokenNumber() { return tokenNumber; }
    public LocalDate getBookingDate() { return bookingDate; }
    public TokenStatus getStatus() { return status; }
    public Integer getCurrentlyServing() { return currentlyServing; }
    public Integer getPatientsAhead() { return patientsAhead; }
    public Integer getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }
}