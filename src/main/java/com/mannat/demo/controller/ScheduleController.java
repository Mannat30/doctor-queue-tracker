
package com.mannat.demo.controller;

import com.mannat.demo.dto.ScheduleRequest;
import com.mannat.demo.dto.ScheduleResponse;
import com.mannat.demo.service.ScheduleService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // Receptionist creates or updates daily schedule
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public ScheduleResponse saveSchedule(
            @Valid @RequestBody ScheduleRequest request,
            Authentication authentication
    ) {
        return scheduleService.saveSchedule(
                request,
                authentication.getName()
        );
    }

    // Fetch schedule for a particular clinic and date
    @GetMapping("/clinics/{clinicId}")
    public ScheduleResponse getSchedule(
            @PathVariable Long clinicId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return scheduleService.getSchedule(clinicId, date);
    }
}
