package com.clinic.application.contract;

import com.clinic.application.dto.AppointmentRequest;
import com.clinic.application.dto.AppointmentResponse;

import java.util.List;

public interface AppointmentService {

    List<AppointmentResponse> getAll();

    AppointmentResponse getById(Long id);

    AppointmentResponse create(AppointmentRequest request);

    AppointmentResponse update(Long id, AppointmentRequest request);

    void delete(Long id);

    AppointmentResponse cancel(Long id);

    AppointmentResponse markAsDone(Long id);

    List<AppointmentResponse> getByDoctor(Long doctorId);

    List<AppointmentResponse> getByPatient(Long patientId);
}
