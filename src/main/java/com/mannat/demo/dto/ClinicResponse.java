
package com.mannat.demo.dto;

public class ClinicResponse {

    private Long id;
    private String name;
    private String doctorName;
    private Integer avgConsultTime;

    public ClinicResponse(
            Long id,
            String name,
            String doctorName,
            Integer avgConsultTime) {

        this.id = id;
        this.name = name;
        this.doctorName = doctorName;
        this.avgConsultTime = avgConsultTime;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public Integer getAvgConsultTime() {
        return avgConsultTime;
    }
}
