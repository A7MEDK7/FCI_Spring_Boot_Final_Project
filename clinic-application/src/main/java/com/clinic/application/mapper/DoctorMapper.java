package com.clinic.application.mapper;

import com.clinic.application.dto.DoctorRequest;
import com.clinic.application.dto.DoctorResponse;
import com.clinic.domain.entity.Doctor;

public final class DoctorMapper {

    private DoctorMapper() {
    }

    public static DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(doctor.getId(), doctor.getName(), doctor.getSpecialty(), doctor.getRoom());
    }

    public static Doctor toEntity(DoctorRequest request) {
        Doctor doctor = new Doctor();
        apply(request, doctor);
        return doctor;
    }

    public static void apply(DoctorRequest request, Doctor doctor) {
        doctor.setName(request.getName().trim());
        doctor.setSpecialty(request.getSpecialty().trim());
        doctor.setRoom(request.getRoom() == null ? null : request.getRoom().trim());
    }
}
