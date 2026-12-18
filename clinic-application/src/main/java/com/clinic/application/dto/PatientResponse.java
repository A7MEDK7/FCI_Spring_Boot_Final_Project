package com.clinic.application.dto;

import java.time.LocalDate;

public class PatientResponse {

    private final Long id;
    private final String name;
    private final String phone;
    private final LocalDate birthDate;
    private final int age;

    public PatientResponse(Long id, String name, String phone, LocalDate birthDate, int age) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public int getAge() {
        return age;
    }
}
