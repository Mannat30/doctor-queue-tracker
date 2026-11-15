
package com.mannat.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "tokens",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "unique_clinic_date_token",
                        columnNames = {
                                "clinic_id",
                                "booking_date",
                                "token_number"
                        }
                ),
                @UniqueConstraint(
                        name = "unique_patient_clinic_day",
                        columnNames = {
                                "patient_id",
                                "clinic_id",
                                "booking_date"
                        }
                )
        }
)
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_number", nullable = false)
    private Integer tokenNumber;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TokenStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    // Patient's estimated travel duration
    @Column(name = "travel_time_minutes")
    private Integer travelTimeMinutes;

    // Expected time at which the patient should reach the clinic
    @Column(name = "expected_arrival_time")
    private LocalDateTime expectedArrivalTime;

    // Actual arrival time, recorded when receptionist confirms arrival
    @Column(name = "actual_arrival_time")
    private LocalDateTime actualArrivalTime;

    // Receptionist-confirmed arrival
    @Column(name = "arrival_confirmed", nullable = false)
    private Boolean arrivalConfirmed = false;

    // Whether the patient arrived late
    @Column(name = "late_arrival", nullable = false)
    private Boolean lateArrival = false;

    // Current queue position; separate from original token number
    @Column(name = "queue_position")
    private Integer queuePosition;

    public Token() {
    }

    public Long getId() {
        return id;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public void setTokenNumber(Integer tokenNumber) {
        this.tokenNumber = tokenNumber;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public User getPatient() {
        return patient;
    }

    public void setPatient(User patient) {
        this.patient = patient;
    }

    public Clinic getClinic() {
        return clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public Integer getTravelTimeMinutes() {
        return travelTimeMinutes;
    }

    public void setTravelTimeMinutes(Integer travelTimeMinutes) {
        this.travelTimeMinutes = travelTimeMinutes;
    }

    public LocalDateTime getExpectedArrivalTime() {
        return expectedArrivalTime;
    }

    public void setExpectedArrivalTime(LocalDateTime expectedArrivalTime) {
        this.expectedArrivalTime = expectedArrivalTime;
    }

    public LocalDateTime getActualArrivalTime() {
        return actualArrivalTime;
    }

    public void setActualArrivalTime(LocalDateTime actualArrivalTime) {
        this.actualArrivalTime = actualArrivalTime;
    }

    public Boolean getArrivalConfirmed() {
        return arrivalConfirmed;
    }

    public void setArrivalConfirmed(Boolean arrivalConfirmed) {
        this.arrivalConfirmed = arrivalConfirmed;
    }

    public Boolean getLateArrival() {
        return lateArrival;
    }

    public void setLateArrival(Boolean lateArrival) {
        this.lateArrival = lateArrival;
    }

    public Integer getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }
}
