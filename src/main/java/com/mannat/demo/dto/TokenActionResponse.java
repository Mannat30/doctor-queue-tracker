
package com.mannat.demo.dto;

import com.mannat.demo.entity.TokenStatus;

import java.time.LocalDate;

public class TokenActionResponse {

    private Long id;
    private Integer tokenNumber;
    private LocalDate bookingDate;
    private TokenStatus status;

    public TokenActionResponse(
            Long id,
            Integer tokenNumber,
            LocalDate bookingDate,
            TokenStatus status) {

        this.id = id;
        this.tokenNumber = tokenNumber;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public TokenStatus getStatus() {
        return status;
    }
}
