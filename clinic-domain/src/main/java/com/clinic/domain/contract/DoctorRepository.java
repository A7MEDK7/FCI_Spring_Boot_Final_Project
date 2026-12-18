package com.clinic.domain.contract;

import com.clinic.domain.entity.Doctor;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository {

    List<Doctor> findAll();

    Optional<Doctor> findById(Long id);

    Doctor save(Doctor doctor);

    void delete(Doctor doctor);
}
