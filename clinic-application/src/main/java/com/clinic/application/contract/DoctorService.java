package com.clinic.application.contract;

import com.clinic.application.dto.DoctorRequest;
import com.clinic.application.dto.DoctorResponse;

import java.util.List;

public interface DoctorService {

    List<DoctorResponse> getAll();

    DoctorResponse getById(Long id);

    DoctorResponse create(DoctorRequest request);

    DoctorResponse update(Long id, DoctorRequest request);

    void delete(Long id);
}
