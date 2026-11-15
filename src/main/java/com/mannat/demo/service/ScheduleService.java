
package com.mannat.demo.service;

import com.mannat.demo.dto.ScheduleRequest;
import com.mannat.demo.dto.ScheduleResponse;
import com.mannat.demo.entity.Clinic;
import com.mannat.demo.entity.DailyClinicSchedule;
import com.mannat.demo.entity.Role;
import com.mannat.demo.entity.User;
import com.mannat.demo.repository.ClinicRepository;
import com.mannat.demo.repository.DailyClinicScheduleRepository;
import com.mannat.demo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class ScheduleService {

    private final DailyClinicScheduleRepository scheduleRepository;
    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;

    public ScheduleService(
            DailyClinicScheduleRepository scheduleRepository,
            ClinicRepository clinicRepository,
            UserRepository userRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.clinicRepository = clinicRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ScheduleResponse saveSchedule(
            ScheduleRequest request,
            String email
    ) {

        User receptionist = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receptionist not found"
                ));

        if (receptionist.getRole() != Role.RECEPTIONIST) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only receptionists can update schedules"
            );
        }

        Clinic existingClinic = clinicRepository
                .findByReceptionist_Id(receptionist.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No clinic found for this receptionist"
                ));

        Clinic clinic = clinicRepository
                .findByIdForUpdate(existingClinic.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Clinic not found"
                ));

        validateSchedule(request);

        DailyClinicSchedule schedule = scheduleRepository
                .findByClinic_IdAndScheduleDate(
                        clinic.getId(),
                        request.getScheduleDate()
                )
                .orElseGet(DailyClinicSchedule::new);

        schedule.setClinic(clinic);
        schedule.setScheduleDate(request.getScheduleDate());
        schedule.setOpeningTime(request.getOpeningTime());
        schedule.setClosingTime(request.getClosingTime());
        schedule.setAvgConsultTime(request.getAvgConsultTime());
        schedule.setBreakStartTime(request.getBreakStartTime());
        schedule.setBreakEndTime(request.getBreakEndTime());
        schedule.setAvailable(
                request.getAvailable() == null || request.getAvailable()
        );

        DailyClinicSchedule saved = scheduleRepository.save(schedule);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ScheduleResponse getSchedule(Long clinicId, LocalDate date) {

        DailyClinicSchedule schedule = scheduleRepository
                .findByClinic_IdAndScheduleDate(clinicId, date)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Schedule not found for this date"
                ));

        return mapToResponse(schedule);
    }

    private void validateSchedule(ScheduleRequest request) {

        if (request.getScheduleDate() == null
                || request.getOpeningTime() == null
                || request.getClosingTime() == null
                || request.getAvgConsultTime() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date, opening time, closing time and consultation time are required"
            );
        }

        if (!request.getOpeningTime().isBefore(request.getClosingTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Opening time must be before closing time"
            );
        }

        if (request.getAvgConsultTime() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Consultation time must be greater than zero"
            );
        }

        boolean hasBreakStart = request.getBreakStartTime() != null;
        boolean hasBreakEnd = request.getBreakEndTime() != null;

        if (hasBreakStart != hasBreakEnd) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both break timings must be provided"
            );
        }

        if (hasBreakStart) {

            if (!request.getBreakStartTime()
                    .isBefore(request.getBreakEndTime())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Break start must be before break end"
                );
            }

            if (request.getBreakStartTime().isBefore(request.getOpeningTime())
                    || request.getBreakEndTime().isAfter(request.getClosingTime())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Break must be within clinic working hours"
                );
            }
        }
    }

    private ScheduleResponse mapToResponse(DailyClinicSchedule schedule) {

        return new ScheduleResponse(
                schedule.getId(),
                schedule.getClinic().getId(),
                schedule.getScheduleDate(),
                schedule.getOpeningTime(),
                schedule.getClosingTime(),
                schedule.getAvgConsultTime(),
                schedule.getBreakStartTime(),
                schedule.getBreakEndTime(),
                schedule.getAvailable()
        );
    }
}
