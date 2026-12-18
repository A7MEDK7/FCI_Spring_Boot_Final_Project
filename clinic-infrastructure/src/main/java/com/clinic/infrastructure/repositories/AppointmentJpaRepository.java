package com.clinic.infrastructure.repositories;

import com.clinic.domain.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentJpaRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientId(Long patientId);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByPatientId(Long patientId);

    boolean existsByDoctorIdAndStartsAt(Long doctorId, LocalDateTime startsAt);

    boolean existsByDoctorIdAndStartsAtAndIdNot(Long doctorId, LocalDateTime startsAt, Long id);

    boolean existsByPatientIdAndStartsAt(Long patientId, LocalDateTime startsAt);

    boolean existsByPatientIdAndStartsAtAndIdNot(Long patientId, LocalDateTime startsAt, Long id);

    long countByDoctorIdAndStartsAtBetween(Long doctorId, LocalDateTime from, LocalDateTime to);

    long countByDoctorIdAndStartsAtBetweenAndIdNot(Long doctorId, LocalDateTime from, LocalDateTime to, Long id);
}
