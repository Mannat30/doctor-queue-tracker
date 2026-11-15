
package com.mannat.demo.repository;

import com.mannat.demo.entity.Token;
import com.mannat.demo.entity.TokenStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    // Check whether patient already has a token today
    boolean existsByPatient_IdAndClinic_IdAndBookingDate(
            Long patientId,
            Long clinicId,
            LocalDate bookingDate
    );
    Optional<Token> findByPatient_IdAndClinic_IdAndBookingDate(
            Long patientId,
            Long clinicId,
            LocalDate bookingDate
    );

    List<Token> findByClinic_IdAndBookingDateOrderByQueuePositionAsc(
            Long clinicId,
            LocalDate bookingDate
    );

    List<Token> findByClinic_IdAndBookingDateAndStatusOrderByQueuePositionAsc(
            Long clinicId,
            LocalDate bookingDate,
            TokenStatus status
    );

    // Get all tokens of a clinic for a particular date
    List<Token> findByClinic_IdAndBookingDateOrderByTokenNumberAsc(
            Long clinicId,
            LocalDate bookingDate
    );

    // Get last token number of the day
    Optional<Token> findTopByClinic_IdAndBookingDateOrderByTokenNumberDesc(
            Long clinicId,
            LocalDate bookingDate
    );

    // Get tokens by status
    List<Token> findByClinic_IdAndBookingDateAndStatusOrderByTokenNumberAsc(
            Long clinicId,
            LocalDate bookingDate,
            TokenStatus status
    );

    // Lock clinic's waiting queue during queue operations
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t FROM Token t
        WHERE t.clinic.id = :clinicId
        AND t.bookingDate = :bookingDate
        AND t.status = :status
        ORDER BY t.tokenNumber ASC
    """)
    List<Token> findByClinicAndDateAndStatusForUpdate(
            @Param("clinicId") Long clinicId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("status") TokenStatus status
    );
}
