
package com.mannat.demo.repository;

import com.mannat.demo.entity.Clinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface ClinicRepository extends JpaRepository<Clinic, Long> {

    boolean existsByReceptionist_Id(Long receptionistId);

    // Find clinic belonging to a receptionist
    Optional<Clinic> findByReceptionist_Id(Long receptionistId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Clinic c WHERE c.id = :id")
    Optional<Clinic> findByIdForUpdate(@Param("id") Long id);
}
