package com.clinic.infrastructure.repositories;

import com.clinic.domain.contract.PatientRepository;
import com.clinic.domain.entity.Patient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter between the domain contract and Spring Data JPA.
 */
@Repository
public class PatientRepositoryImpl implements PatientRepository {

    private final PatientJpaRepository jpaRepository;

    public PatientRepositoryImpl(PatientJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Patient> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Patient> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Patient save(Patient patient) {
        return jpaRepository.save(patient);
    }

    @Override
    public void delete(Patient patient) {
        jpaRepository.delete(patient);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return jpaRepository.existsByPhone(phone);
    }

    @Override
    public boolean existsByPhoneAndIdNot(String phone, Long id) {
        return jpaRepository.existsByPhoneAndIdNot(phone, id);
    }
}
