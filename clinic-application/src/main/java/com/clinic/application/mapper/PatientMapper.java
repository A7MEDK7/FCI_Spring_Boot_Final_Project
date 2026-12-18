package com.clinic.application.mapper;

import com.clinic.application.dto.PatientRequest;
import com.clinic.application.dto.PatientResponse;
import com.clinic.domain.entity.Patient;

import java.time.LocalDate;
import java.time.Period;

public final class PatientMapper {

    private PatientMapper() {
    }

    public static PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getPhone(),
                patient.getBirthDate(),
                calculateAge(patient.getBirthDate()));
    }

    public static Patient toEntity(PatientRequest request) {
        Patient patient = new Patient();
        apply(request, patient);
        return patient;
    }

    public static void apply(PatientRequest request, Patient patient) {
        patient.setName(request.getName().trim());
        patient.setPhone(request.getPhone().trim());
        patient.setBirthDate(request.getBirthDate());
    }

    private static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return 0;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}
