package com.clinic.application.mapper;

import com.clinic.application.dto.AppointmentResponse;
import com.clinic.domain.entity.Appointment;

public final class AppointmentMapper {

    private AppointmentMapper() {
    }

    public static AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getStartsAt(),
                appointment.getReason(),
                appointment.getStatus());
    }
}
