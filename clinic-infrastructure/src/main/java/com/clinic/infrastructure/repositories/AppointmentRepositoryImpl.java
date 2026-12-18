package com.clinic.infrastructure.repositories;

import com.clinic.domain.contract.AppointmentRepository;
import com.clinic.domain.entity.Appointment;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adapter between the domain contract and Spring Data JPA.
 */
@Repository
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private final AppointmentJpaRepository jpaRepository;

    public AppointmentRepositoryImpl(AppointmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Appointment> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Appointment save(Appointment appointment) {
        return jpaRepository.save(appointment);
    }

    @Override
    public void delete(Appointment appointment) {
        jpaRepository.delete(appointment);
    }

    @Override
    public List<Appointment> findByDoctorId(Long doctorId) {
        return jpaRepository.findByDoctorId(doctorId);
    }

    @Override
    public List<Appointment> findByPatientId(Long patientId) {
        return jpaRepository.findByPatientId(patientId);
    }

    @Override
    public boolean existsByDoctorId(Long doctorId) {
        return jpaRepository.existsByDoctorId(doctorId);
    }

    @Override
    public boolean existsByPatientId(Long patientId) {
        return jpaRepository.existsByPatientId(patientId);
    }

    @Override
    public boolean existsByDoctorIdAndStartsAt(Long doctorId, LocalDateTime startsAt) {
        return jpaRepository.existsByDoctorIdAndStartsAt(doctorId, startsAt);
    }

    @Override
    public boolean existsByDoctorIdAndStartsAtAndIdNot(Long doctorId, LocalDateTime startsAt, Long id) {
        return jpaRepository.existsByDoctorIdAndStartsAtAndIdNot(doctorId, startsAt, id);
    }

    @Override
    public boolean existsByPatientIdAndStartsAt(Long patientId, LocalDateTime startsAt) {
        return jpaRepository.existsByPatientIdAndStartsAt(patientId, startsAt);
    }

    @Override
    public boolean existsByPatientIdAndStartsAtAndIdNot(Long patientId, LocalDateTime startsAt, Long id) {
        return jpaRepository.existsByPatientIdAndStartsAtAndIdNot(patientId, startsAt, id);
    }

    @Override
    public long countByDoctorIdAndStartsAtBetween(Long doctorId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.countByDoctorIdAndStartsAtBetween(doctorId, from, to);
    }

    @Override
    public long countByDoctorIdAndStartsAtBetweenAndIdNot(Long doctorId, LocalDateTime from, LocalDateTime to, Long id) {
        return jpaRepository.countByDoctorIdAndStartsAtBetweenAndIdNot(doctorId, from, to, id);
    }
}
