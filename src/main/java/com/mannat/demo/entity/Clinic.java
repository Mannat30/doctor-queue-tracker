package com.mannat.demo.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "clinics")
public class Clinic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "doctor_name", nullable = false)
    private String doctorName;

    @Column(name = "avg_consult_time", nullable = false)
    private Integer avgConsultTime;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "receptionist_id",
            nullable = false,
            unique = true
    )
    private User receptionist;

    public Clinic() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Integer getAvgConsultTime() {
        return avgConsultTime;
    }

    public void setAvgConsultTime(Integer avgConsultTime) {
        this.avgConsultTime = avgConsultTime;
    }

    public User getReceptionist() {
        return receptionist;
    }

    public void setReceptionist(User receptionist) {
        this.receptionist = receptionist;
    }
}