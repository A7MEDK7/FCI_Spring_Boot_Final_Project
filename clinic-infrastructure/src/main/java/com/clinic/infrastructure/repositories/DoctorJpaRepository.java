package com.clinic.infrastructure.repositories;

import com.clinic.domain.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorJpaRepository extends JpaRepository<Doctor, Long> {
}
