
package com.mannat.demo.controller;

import com.mannat.demo.dto.ClinicRequest;
import com.mannat.demo.dto.ClinicResponse;
import com.mannat.demo.service.ClinicService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clinics")
public class ClinicController {

    private final ClinicService clinicService;

    public ClinicController(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    // CREATE CLINIC
    @PostMapping
    public ResponseEntity<ClinicResponse> createClinic(
            @Valid @RequestBody ClinicRequest request,
            Authentication authentication) {

        ClinicResponse response = clinicService.createClinic(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL CLINICS
    @GetMapping
    public ResponseEntity<List<ClinicResponse>> getAllClinics() {

        return ResponseEntity.ok(
                clinicService.getAllClinics()
        );
    }

    // GET MY CLINIC
    @GetMapping("/my-clinic")
    public ResponseEntity<ClinicResponse> getMyClinic(
            Authentication authentication) {

        return ResponseEntity.ok(
                clinicService.getMyClinic(authentication.getName())
        );
    }

    // GET CLINIC BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ClinicResponse> getClinicById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                clinicService.getClinicById(id)
        );
    }
}
