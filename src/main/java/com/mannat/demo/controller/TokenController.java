
package com.mannat.demo.controller;

import com.mannat.demo.dto.BookTokenRequest;
import com.mannat.demo.dto.QueueTokenResponse;
import com.mannat.demo.dto.TokenActionResponse;
import com.mannat.demo.dto.TokenResponse;
import com.mannat.demo.entity.Token;
import com.mannat.demo.service.TokenService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/tokens")
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    // COMMON METHOD TO CONVERT TOKEN ENTITY INTO DTO
    private TokenActionResponse convertToResponse(Token token) {
        return new TokenActionResponse(
                token.getId(),
                token.getTokenNumber(),
                token.getBookingDate(),
                token.getStatus()
        );
    }

    // 1. BOOK TOKEN
    @PostMapping("/clinics/{clinicId}/book")
    public ResponseEntity<TokenActionResponse> bookToken(
            @PathVariable Long clinicId,
            @Valid @RequestBody BookTokenRequest request,
            Authentication authentication) {

        Token token = tokenService.bookToken(
                clinicId,
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertToResponse(token));
    }

    // 2. CALL NEXT PATIENT
    @PostMapping("/clinics/{clinicId}/call-next")
    public ResponseEntity<TokenActionResponse> callNext(
            @PathVariable Long clinicId,
            Authentication authentication) {

        Token token = tokenService.callNext(
                clinicId,
                authentication.getName()
        );

        return ResponseEntity.ok(convertToResponse(token));
    }

    // 3. SKIP TOKEN
    @PutMapping("/{tokenId}/skip")
    public ResponseEntity<TokenActionResponse> skipToken(
            @PathVariable Long tokenId,
            Authentication authentication) {

        Token token = tokenService.skipToken(
                tokenId,
                authentication.getName()
        );

        return ResponseEntity.ok(convertToResponse(token));
    }

    // 4. MARK TOKEN AS DONE
    @PutMapping("/{tokenId}/done")
    public ResponseEntity<TokenActionResponse> markDone(
            @PathVariable Long tokenId,
            Authentication authentication) {

        Token token = tokenService.markDone(
                tokenId,
                authentication.getName()
        );

        return ResponseEntity.ok(convertToResponse(token));
    }

    // 7. CONFIRM PATIENT ARRIVAL
    @PutMapping("/{tokenId}/confirm-arrival")
    public ResponseEntity<TokenActionResponse> confirmArrival(
            @PathVariable Long tokenId,
            Authentication authentication) {

        Token token = tokenService.confirmArrival(
                tokenId,
                authentication.getName()
        );

        return ResponseEntity.ok(convertToResponse(token));
    }

    // 5. GET PATIENT TOKEN STATUS
    @GetMapping("/clinics/{clinicId}/my-status")
    public ResponseEntity<TokenResponse> getPatientStatus(
            @PathVariable Long clinicId,
            @RequestParam(required = false) LocalDate date,
            Authentication authentication) {

        TokenResponse response = tokenService.getPatientStatus(
                clinicId,
                date == null ? LocalDate.now() : date,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    // 6. GET RECEPTIONIST QUEUE
    @GetMapping("/clinics/{clinicId}/queue")
    public ResponseEntity<List<QueueTokenResponse>> getClinicQueue(
            @PathVariable Long clinicId,
            @RequestParam(required = false) LocalDate date,
            Authentication authentication) {

        List<QueueTokenResponse> queue =
                tokenService.getClinicQueue(
                        clinicId,
                        date == null ? LocalDate.now() : date,
                        authentication.getName()
                );

        return ResponseEntity.ok(queue);
    }

}
