package com.clinic.application.contract;

import com.clinic.application.dto.PatientRequest;
import com.clinic.application.dto.PatientResponse;

import java.util.List;

public interface PatientService {

    List<PatientResponse> getAll();

    PatientResponse getById(Long id);

    PatientResponse create(PatientRequest request);

    PatientResponse update(Long id, PatientRequest request);

    void delete(Long id);
}
