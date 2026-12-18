package com.clinic.domain.contract;

import com.clinic.domain.entity.Patient;

import java.util.List;
import java.util.Optional;

public interface PatientRepository {

    List<Patient> findAll();

    Optional<Patient> findById(Long id);

    Patient save(Patient patient);

    void delete(Patient patient);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
