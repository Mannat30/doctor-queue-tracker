
package com.mannat.demo.service;

import com.mannat.demo.dto.ClinicRequest;
import com.mannat.demo.dto.ClinicResponse;
import com.mannat.demo.entity.Clinic;
import com.mannat.demo.entity.Role;
import com.mannat.demo.entity.User;
import com.mannat.demo.exception.ResourceNotFoundException;
import com.mannat.demo.repository.ClinicRepository;
import com.mannat.demo.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClinicService {

    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;

    public ClinicService(
            ClinicRepository clinicRepository,
            UserRepository userRepository) {

        this.clinicRepository = clinicRepository;
        this.userRepository = userRepository;
    }

    // CREATE CLINIC
    public ClinicResponse createClinic(
            ClinicRequest request,
            String email) {

        User receptionist = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (receptionist.getRole() != Role.RECEPTIONIST) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only receptionists can create clinics"
            );
        }

        if (clinicRepository.existsByReceptionist_Id(receptionist.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Receptionist already has a clinic"
            );
        }

        Clinic clinic = new Clinic();
        clinic.setName(request.getName());
        clinic.setDoctorName(request.getDoctorName());
        clinic.setAvgConsultTime(request.getAvgConsultTime());
        clinic.setReceptionist(receptionist);

        Clinic savedClinic = clinicRepository.save(clinic);

        return new ClinicResponse(
                savedClinic.getId(),
                savedClinic.getName(),
                savedClinic.getDoctorName(),
                savedClinic.getAvgConsultTime()
        );
    }

    // GET ALL CLINICS
    public List<ClinicResponse> getAllClinics() {

        return clinicRepository.findAll()
                .stream()
                .map(clinic -> new ClinicResponse(
                        clinic.getId(),
                        clinic.getName(),
                        clinic.getDoctorName(),
                        clinic.getAvgConsultTime()
                ))
                .toList();
    }

    // GET LOGGED-IN RECEPTIONIST'S CLINIC
    public ClinicResponse getMyClinic(String email) {

        User receptionist = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (receptionist.getRole() != Role.RECEPTIONIST) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only receptionists can access their clinic"
            );
        }

        Clinic clinic = clinicRepository
                .findByReceptionist_Id(receptionist.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No clinic found for this receptionist"
                        ));

        return new ClinicResponse(
                clinic.getId(),
                clinic.getName(),
                clinic.getDoctorName(),
                clinic.getAvgConsultTime()
        );
    }

    // GET CLINIC BY ID
    public ClinicResponse getClinicById(Long clinicId) {

        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found"));

        return new ClinicResponse(
                clinic.getId(),
                clinic.getName(),
                clinic.getDoctorName(),
                clinic.getAvgConsultTime()
        );
    }
}
