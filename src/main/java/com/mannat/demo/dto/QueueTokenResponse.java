
package com.mannat.demo.dto;

import com.mannat.demo.entity.TokenStatus;

import java.time.LocalDate;

public class QueueTokenResponse {

    private Long id;
    private int tokenNumber;
    private String patientName;
    private TokenStatus status;
    private LocalDate bookingDate;

    public QueueTokenResponse(
            Long id,
            int tokenNumber,
            String patientName,
            TokenStatus status,
            LocalDate bookingDate) {

        this.id = id;
        this.tokenNumber = tokenNumber;
        this.patientName = patientName;
        this.status = status;
        this.bookingDate = bookingDate;
    }

    public Long getId() {
        return id;
    }

    public int getTokenNumber() {
        return tokenNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }
}
