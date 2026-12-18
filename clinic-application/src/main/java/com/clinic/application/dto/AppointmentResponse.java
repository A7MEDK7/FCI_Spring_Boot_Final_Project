package com.clinic.application.dto;

import com.clinic.domain.enums.AppointmentStatus;

import java.time.LocalDateTime;

public class AppointmentResponse {

    private final Long id;
    private final Long doctorId;
    private final String doctorName;
    private final Long patientId;
    private final String patientName;
    private final LocalDateTime startsAt;
    private final String reason;
    private final AppointmentStatus status;

    public AppointmentResponse(Long id, Long doctorId, String doctorName, Long patientId, String patientName,
                               LocalDateTime startsAt, String reason, AppointmentStatus status) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.patientName = patientName;
        this.startsAt = startsAt;
        this.reason = reason;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public String getReason() {
        return reason;
    }

    public AppointmentStatus getStatus() {
        return status;
    }
}
