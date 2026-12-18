package com.clinic.application.dto;

public class DoctorResponse {

    private final Long id;
    private final String name;
    private final String specialty;
    private final String room;

    public DoctorResponse(Long id, String name, String specialty, String room) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.room = room;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getRoom() {
        return room;
    }
}
