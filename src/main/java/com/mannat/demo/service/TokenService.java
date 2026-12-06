
package com.mannat.demo.service;

import com.mannat.demo.dto.BookTokenRequest;
import com.mannat.demo.dto.QueueTokenResponse;
import com.mannat.demo.dto.TokenResponse;
import com.mannat.demo.entity.Clinic;
import com.mannat.demo.entity.DailyClinicSchedule;
import com.mannat.demo.entity.Role;
import com.mannat.demo.entity.Token;
import com.mannat.demo.entity.TokenStatus;
import com.mannat.demo.entity.User;
import com.mannat.demo.exception.ResourceNotFoundException;
import com.mannat.demo.repository.ClinicRepository;
import com.mannat.demo.repository.DailyClinicScheduleRepository;
import com.mannat.demo.repository.TokenRepository;
import com.mannat.demo.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TokenService {

    private final TokenRepository tokenRepository;
    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;
    private final DailyClinicScheduleRepository scheduleRepository;

    public TokenService(
            TokenRepository tokenRepository,
            ClinicRepository clinicRepository,
            UserRepository userRepository,
            DailyClinicScheduleRepository scheduleRepository) {

        this.tokenRepository = tokenRepository;
        this.clinicRepository = clinicRepository;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
    }

    // 1. BOOK TOKEN
    @Transactional
    public Token bookToken(Long clinicId, BookTokenRequest request, String email) {
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        if (patient.getRole() != Role.PATIENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only patients can book tokens");
        }

        LocalDateTime bookingTime = LocalDateTime.now();
        LocalDate today = bookingTime.toLocalDate();
        LocalDate bookingDate = request.getBookingDate();

        if (bookingDate == null || bookingDate.isBefore(today) || bookingDate.isAfter(today.plusDays(7))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Booking date must be between today and the next 7 days");
        }

        Clinic clinic = clinicRepository.findByIdForUpdate(clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));

        DailyClinicSchedule schedule = scheduleRepository
                .findByClinic_IdAndScheduleDate(clinicId, bookingDate)
                .orElse(null);

        if (bookingDate.isAfter(today) && schedule == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Clinic schedule has not been published for the selected date");
        }

        if (schedule != null) {
            if (!Boolean.TRUE.equals(schedule.getAvailable())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Clinic is unavailable on the selected date");
            }

            if (bookingDate.equals(today)
                    && !LocalTime.now().isBefore(schedule.getClosingTime())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Clinic booking hours are over for today");
            }
        }

        if (tokenRepository.existsByPatient_IdAndClinic_IdAndBookingDate(
                patient.getId(), clinicId, bookingDate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You have already booked a token for this clinic on the selected date");
        }

        int nextTokenNumber = tokenRepository
                .findTopByClinic_IdAndBookingDateOrderByTokenNumberDesc(clinicId, bookingDate)
                .map(token -> token.getTokenNumber() + 1)
                .orElse(1);

        int nextQueuePosition = tokenRepository
                .findByClinic_IdAndBookingDateOrderByQueuePositionAsc(clinicId, bookingDate)
                .stream()
                .map(Token::getQueuePosition)
                .filter(position -> position != null)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        LocalDateTime expectedArrivalTime = bookingDate.equals(today)
                ? bookingTime.plusMinutes(request.getTravelTimeMinutes())
                : null;

        Token token = new Token();
        token.setTokenNumber(nextTokenNumber);
        token.setQueuePosition(nextQueuePosition);
        token.setBookingDate(bookingDate);
        token.setStatus(TokenStatus.WAITING);
        token.setPatient(patient);
        token.setClinic(clinic);
        token.setTravelTimeMinutes(request.getTravelTimeMinutes());
        token.setExpectedArrivalTime(expectedArrivalTime);
        token.setArrivalConfirmed(false);
        token.setLateArrival(false);

        return tokenRepository.save(token);
    }

    // 2. GET TODAY'S QUEUE FOR RECEPTIONIST
    @Transactional(readOnly = true)
    public List<QueueTokenResponse> getClinicQueue(
            Long clinicId, LocalDate bookingDate, String email) {

        User receptionist = getReceptionist(email);
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));
        checkClinicOwnership(clinic, receptionist);

        List<Token> tokens = tokenRepository
                .findByClinic_IdAndBookingDateOrderByQueuePositionAsc(clinicId, bookingDate);

        return sortByQueuePosition(tokens).stream()
                .map(token -> new QueueTokenResponse(
                        token.getId(),
                        token.getTokenNumber(),
                        token.getPatient().getName(),
                        token.getStatus(),
                        token.getBookingDate()
                ))
                .toList();
    }

    // 3. CALL NEXT PATIENT
    @Transactional
    public Token callNext(Long clinicId, String email) {

        User receptionist = getReceptionist(email);

        Clinic clinic = clinicRepository.findByIdForUpdate(clinicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found"));

        checkClinicOwnership(clinic, receptionist);

        LocalDate today = LocalDate.now();

        List<Token> calledTokens =
                tokenRepository.findByClinic_IdAndBookingDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.CALLED
                );

        if (!calledTokens.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A patient is already being served"
            );
        }

        List<Token> waitingTokens =
                tokenRepository
                        .findByClinic_IdAndBookingDateAndStatusOrderByQueuePositionAsc(
                                clinicId,
                                today,
                                TokenStatus.WAITING
                        );

        waitingTokens = sortByQueuePosition(waitingTokens);

        if (waitingTokens.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No waiting patients"
            );
        }

        Token nextToken = waitingTokens.get(0);
        nextToken.setStatus(TokenStatus.CALLED);

        return tokenRepository.save(nextToken);
    }

    // 4. SKIP TOKEN
    @Transactional
    public Token skipToken(Long tokenId, String email) {

        User receptionist = getReceptionist(email);

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Token not found"));

        Clinic clinic = clinicRepository.findByIdForUpdate(
                        token.getClinic().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found"));

        checkClinicOwnership(clinic, receptionist);

        if (!token.getBookingDate().equals(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only today's tokens can be skipped"
            );
        }

        if (token.getStatus() != TokenStatus.WAITING
                && token.getStatus() != TokenStatus.CALLED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only waiting or called tokens can be skipped"
            );
        }

        token.setStatus(TokenStatus.SKIPPED);

        return tokenRepository.save(token);
    }

    // 5. MARK TOKEN AS DONE
    @Transactional
    public Token markDone(Long tokenId, String email) {

        User receptionist = getReceptionist(email);

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Token not found"));

        Clinic clinic = clinicRepository.findByIdForUpdate(
                        token.getClinic().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found"));

        checkClinicOwnership(clinic, receptionist);

        if (!token.getBookingDate().equals(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only today's tokens can be completed"
            );
        }

        if (token.getStatus() != TokenStatus.CALLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only a called token can be marked as done"
            );
        }

        token.setStatus(TokenStatus.DONE);

        return tokenRepository.save(token);
    }

    // 6. CONFIRM PATIENT ARRIVAL
    @Transactional
    public Token confirmArrival(Long tokenId, String email) {

        User receptionist = getReceptionist(email);

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Token not found"));

        Clinic clinic = clinicRepository.findByIdForUpdate(
                        token.getClinic().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found"));

        checkClinicOwnership(clinic, receptionist);

        if (!token.getBookingDate().equals(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only today's tokens can have arrival confirmed"
            );
        }

        if (Boolean.TRUE.equals(token.getArrivalConfirmed())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient arrival has already been confirmed"
            );
        }

        if (token.getStatus() != TokenStatus.WAITING
                && token.getStatus() != TokenStatus.CALLED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Arrival cannot be confirmed for this token"
            );
        }

        LocalDateTime actualArrivalTime = LocalDateTime.now();

        token.setActualArrivalTime(actualArrivalTime);
        token.setArrivalConfirmed(true);

        boolean late = token.getExpectedArrivalTime() != null
                && actualArrivalTime.isAfter(
                token.getExpectedArrivalTime()
        );

        token.setLateArrival(late);

        // Move late patient to the end only if still waiting
        if (late && token.getStatus() == TokenStatus.WAITING) {

            List<Token> waitingTokens =
                    tokenRepository
                            .findByClinic_IdAndBookingDateAndStatusOrderByQueuePositionAsc(
                                    clinic.getId(),
                                    LocalDate.now(),
                                    TokenStatus.WAITING
                            );

            int lastPosition = waitingTokens.stream()
                    .map(Token::getQueuePosition)
                    .filter(position -> position != null)
                    .max(Integer::compareTo)
                    .orElse(0);

            token.setQueuePosition(lastPosition + 1);
        }

        return tokenRepository.save(token);
    }

    // 7. GET PATIENT TOKEN STATUS
    @Transactional(readOnly = true)
    public TokenResponse getPatientStatus(Long clinicId, LocalDate bookingDate, String email) {
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        if (patient.getRole() != Role.PATIENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only patients can view their token status");
        }

        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));

        Token patientToken = tokenRepository
                .findByPatient_IdAndClinic_IdAndBookingDate(
                        patient.getId(), clinicId, bookingDate)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "You have not booked a token for this date"));

        // Future bookings are reservations, not an active live queue.
        if (bookingDate.isAfter(LocalDate.now())) {
            return new TokenResponse(
                    patientToken.getId(),
                    patientToken.getTokenNumber(),
                    patientToken.getBookingDate(),
                    patientToken.getStatus(),
                    0,
                    0,
                    0
            );
        }

        LocalDateTime now = LocalDateTime.now();
        List<Token> calledTokens = tokenRepository
                .findByClinic_IdAndBookingDateAndStatusOrderByTokenNumberAsc(
                        clinicId, bookingDate, TokenStatus.CALLED);

        int currentlyServing = calledTokens.stream()
                .findFirst()
                .map(Token::getTokenNumber)
                .orElse(0);

        long patientsAhead = 0;
        if (patientToken.getStatus() == TokenStatus.WAITING
                && patientToken.getQueuePosition() != null) {
            List<Token> waitingTokens = tokenRepository
                    .findByClinic_IdAndBookingDateAndStatusOrderByQueuePositionAsc(
                            clinicId, bookingDate, TokenStatus.WAITING);
            patientsAhead = waitingTokens.stream()
                    .filter(token -> token.getQueuePosition() != null
                            && token.getQueuePosition() < patientToken.getQueuePosition())
                    .count();
        }

        DailyClinicSchedule schedule = scheduleRepository
                .findByClinic_IdAndScheduleDate(clinicId, bookingDate)
                .orElse(null);
        int avgConsultTime = schedule != null
                ? schedule.getAvgConsultTime()
                : clinic.getAvgConsultTime();

        long consultationsBeforePatient = patientsAhead;
        if (patientToken.getStatus() == TokenStatus.WAITING && !calledTokens.isEmpty()) {
            consultationsBeforePatient++;
        }

        long estimatedWaitMinutes = calculateWaitMinutes(
                now, consultationsBeforePatient, avgConsultTime, schedule);

        return new TokenResponse(
                patientToken.getId(),
                patientToken.getTokenNumber(),
                patientToken.getBookingDate(),
                patientToken.getStatus(),
                currentlyServing,
                (int) patientsAhead,
                (int) estimatedWaitMinutes
        );
    }

    // 8. BREAK-AWARE WAITING TIME CALCULATION
    private long calculateWaitMinutes(
            LocalDateTime now,
            long consultationsBeforePatient,
            int avgConsultTime,
            DailyClinicSchedule schedule) {

        LocalDateTime estimatedTime = now;

        if (schedule != null) {

            if (!Boolean.TRUE.equals(schedule.getAvailable())) {
                return 0;
            }

            LocalDateTime openingTime =
                    schedule.getScheduleDate()
                            .atTime(schedule.getOpeningTime());

            if (estimatedTime.isBefore(openingTime)) {
                estimatedTime = openingTime;
            }

            // If current time is inside the break, wait until it ends
            if (schedule.getBreakStartTime() != null
                    && schedule.getBreakEndTime() != null) {

                LocalDateTime breakStart =
                        schedule.getScheduleDate()
                                .atTime(schedule.getBreakStartTime());

                LocalDateTime breakEnd =
                        schedule.getScheduleDate()
                                .atTime(schedule.getBreakEndTime());

                if (!estimatedTime.isBefore(breakStart)
                        && estimatedTime.isBefore(breakEnd)) {
                    estimatedTime = breakEnd;
                }
            }
        }

        for (int i = 0; i < consultationsBeforePatient; i++) {

            estimatedTime = estimatedTime.plusMinutes(avgConsultTime);

            if (schedule != null
                    && schedule.getBreakStartTime() != null
                    && schedule.getBreakEndTime() != null) {

                LocalDateTime breakStart =
                        schedule.getScheduleDate()
                                .atTime(schedule.getBreakStartTime());

                LocalDateTime breakEnd =
                        schedule.getScheduleDate()
                                .atTime(schedule.getBreakEndTime());

                if (estimatedTime.isAfter(breakStart)
                        && estimatedTime.isBefore(breakEnd)) {
                    estimatedTime = breakEnd;
                }
            }
        }

        // Do not return negative waiting time
        return Math.max(
                0,
                Duration.between(now, estimatedTime).toMinutes()
        );
    }

    // 9. SORT BY ACTUAL QUEUE POSITION
    private List<Token> sortByQueuePosition(List<Token> tokens) {

        return tokens.stream()
                .sorted(
                        Comparator.comparing(
                                Token::getQueuePosition,
                                Comparator.nullsLast(Integer::compareTo)
                        ).thenComparing(Token::getTokenNumber)
                )
                .toList();
    }

    // 10. FIND RECEPTIONIST
    private User getReceptionist(String email) {

        User receptionist = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Receptionist not found"));

        if (receptionist.getRole() != Role.RECEPTIONIST) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only receptionists can perform this action"
            );
        }

        return receptionist;
    }

    // 11. CHECK CLINIC OWNERSHIP
    private void checkClinicOwnership(
            Clinic clinic,
            User receptionist) {

        if (clinic.getReceptionist() == null
                || !clinic.getReceptionist().getId()
                .equals(receptionist.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to manage this clinic"
            );
        }
    }
}
