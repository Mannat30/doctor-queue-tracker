package com.mannat.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ClinicRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String doctorName;

    @NotNull
    @Positive
    private Integer avgConsultTime;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Integer getAvgConsultTime() { return avgConsultTime; }
    public void setAvgConsultTime(Integer avgConsultTime) {
        this.avgConsultTime = avgConsultTime;
    }
}