
package com.mannat.demo.service;

import com.mannat.demo.dto.BookTokenRequest;
import com.mannat.demo.entity.Clinic;
import com.mannat.demo.entity.Role;
import com.mannat.demo.entity.Token;
import com.mannat.demo.entity.TokenStatus;
import com.mannat.demo.entity.User;

import com.mannat.demo.repository.ClinicRepository;
import com.mannat.demo.repository.DailyClinicScheduleRepository;
import com.mannat.demo.repository.TokenRepository;
import com.mannat.demo.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private ClinicRepository clinicRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DailyClinicScheduleRepository scheduleRepository;

    @InjectMocks
    private TokenService tokenService;

    // TEST 1: SUCCESSFUL TOKEN BOOKING

    @Test
    void shouldBookTokenSuccessfully() {

        User patient = new User();

        ReflectionTestUtils.setField(patient, "id", 1L);

        patient.setEmail("patient@test.com");
        patient.setRole(Role.PATIENT);

        Clinic clinic = new Clinic();

        BookTokenRequest request = new BookTokenRequest();
        request.setBookingDate(LocalDate.now());
        request.setTravelTimeMinutes(25);

        when(userRepository.findByEmail("patient@test.com"))
                .thenReturn(Optional.of(patient));

        when(clinicRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(clinic));

        when(scheduleRepository.findByClinic_IdAndScheduleDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(tokenRepository.existsByPatient_IdAndClinic_IdAndBookingDate(
                eq(1L), eq(1L), any(LocalDate.class)))
                .thenReturn(false);

        when(tokenRepository
                .findTopByClinic_IdAndBookingDateOrderByTokenNumberDesc(
                        eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(tokenRepository
                .findByClinic_IdAndBookingDateOrderByQueuePositionAsc(
                        eq(1L), any(LocalDate.class)))
                .thenReturn(List.of());

        when(tokenRepository.save(any(Token.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Token result = tokenService.bookToken(
                1L,
                request,
                "patient@test.com"
        );

        assertNotNull(result);
        assertEquals(1, result.getTokenNumber());
        assertEquals(1, result.getQueuePosition());
        assertEquals(TokenStatus.WAITING, result.getStatus());
        assertEquals(LocalDate.now(), result.getBookingDate());

        assertEquals(25, result.getTravelTimeMinutes());
        assertNotNull(result.getExpectedArrivalTime());

        assertFalse(result.getArrivalConfirmed());
        assertFalse(result.getLateArrival());

        verify(tokenRepository).save(any(Token.class));
    }

    // TEST 2: PREVENT DUPLICATE BOOKING

    @Test
    void shouldNotAllowDuplicateBooking() {

        User patient = new User();

        ReflectionTestUtils.setField(patient, "id", 1L);

        patient.setEmail("patient@test.com");
        patient.setRole(Role.PATIENT);

        Clinic clinic = new Clinic();

        BookTokenRequest request = new BookTokenRequest();
        request.setBookingDate(LocalDate.now());
        request.setTravelTimeMinutes(25);

        when(userRepository.findByEmail("patient@test.com"))
                .thenReturn(Optional.of(patient));

        when(clinicRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(clinic));

        when(scheduleRepository.findByClinic_IdAndScheduleDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(tokenRepository.existsByPatient_IdAndClinic_IdAndBookingDate(
                eq(1L), eq(1L), any(LocalDate.class)))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> tokenService.bookToken(
                        1L,
                        request,
                        "patient@test.com"
                )
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(tokenRepository, never()).save(any(Token.class));
    }

    // TEST 3: RECEPTIONIST CANNOT BOOK TOKEN

    @Test
    void shouldNotAllowReceptionistToBookToken() {

        User receptionist = new User();

        receptionist.setEmail("reception@test.com");
        receptionist.setRole(Role.RECEPTIONIST);

        BookTokenRequest request = new BookTokenRequest();
        request.setBookingDate(LocalDate.now());
        request.setTravelTimeMinutes(25);

        when(userRepository.findByEmail("reception@test.com"))
                .thenReturn(Optional.of(receptionist));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> tokenService.bookToken(
                        1L,
                        request,
                        "reception@test.com"
                )
        );

        assertEquals(403, exception.getStatusCode().value());

        verify(clinicRepository, never())
                .findByIdForUpdate(anyLong());

        verify(tokenRepository, never())
                .save(any(Token.class));
    }
}
