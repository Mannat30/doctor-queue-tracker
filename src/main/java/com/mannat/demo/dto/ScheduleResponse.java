
package com.mannat.demo.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class ScheduleResponse {

    private Long id;
    private Long clinicId;
    private LocalDate scheduleDate;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Integer avgConsultTime;
    private LocalTime breakStartTime;
    private LocalTime breakEndTime;
    private Boolean available;

    public ScheduleResponse(
            Long id,
            Long clinicId,
            LocalDate scheduleDate,
            LocalTime openingTime,
            LocalTime closingTime,
            Integer avgConsultTime,
            LocalTime breakStartTime,
            LocalTime breakEndTime,
            Boolean available
    ) {
        this.id = id;
        this.clinicId = clinicId;
        this.scheduleDate = scheduleDate;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.avgConsultTime = avgConsultTime;
        this.breakStartTime = breakStartTime;
        this.breakEndTime = breakEndTime;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getClinicId() {
        return clinicId;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public Integer getAvgConsultTime() {
        return avgConsultTime;
    }

    public LocalTime getBreakStartTime() {
        return breakStartTime;
    }

    public LocalTime getBreakEndTime() {
        return breakEndTime;
    }

    public Boolean getAvailable() {
        return available;
    }
}
