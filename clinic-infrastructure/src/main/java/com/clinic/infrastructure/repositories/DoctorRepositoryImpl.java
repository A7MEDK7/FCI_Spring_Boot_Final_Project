package com.clinic.infrastructure.repositories;

import com.clinic.domain.contract.DoctorRepository;
import com.clinic.domain.entity.Doctor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter between the domain contract and Spring Data JPA.
 */
@Repository
public class DoctorRepositoryImpl implements DoctorRepository {

    private final DoctorJpaRepository jpaRepository;

    public DoctorRepositoryImpl(DoctorJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Doctor> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Doctor> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Doctor save(Doctor doctor) {
        return jpaRepository.save(doctor);
    }

    @Override
    public void delete(Doctor doctor) {
        jpaRepository.delete(doctor);
    }
}
