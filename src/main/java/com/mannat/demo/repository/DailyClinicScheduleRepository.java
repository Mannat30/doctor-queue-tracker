
package com.mannat.demo.repository;

import com.mannat.demo.entity.DailyClinicSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyClinicScheduleRepository
        extends JpaRepository<DailyClinicSchedule, Long> {

    Optional<DailyClinicSchedule> findByClinic_IdAndScheduleDate(
            Long clinicId,
            LocalDate scheduleDate
    );

    boolean existsByClinic_IdAndScheduleDate(
            Long clinicId,
            LocalDate scheduleDate
    );
}
