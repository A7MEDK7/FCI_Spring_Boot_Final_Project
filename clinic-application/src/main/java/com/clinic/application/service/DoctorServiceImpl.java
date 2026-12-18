package com.clinic.application.service;

import com.clinic.application.contract.DoctorService;
import com.clinic.application.dto.DoctorRequest;
import com.clinic.application.dto.DoctorResponse;
import com.clinic.application.mapper.DoctorMapper;
import com.clinic.domain.contract.AppointmentRepository;
import com.clinic.domain.contract.DoctorRepository;
import com.clinic.domain.entity.Doctor;
import com.clinic.domain.exception.ConflictException;
import com.clinic.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public List<DoctorResponse> getAll() {
        return doctorRepository.findAll().stream().map(DoctorMapper::toResponse).toList();
    }

    @Override
    public DoctorResponse getById(Long id) {
        return DoctorMapper.toResponse(findDoctor(id));
    }

    @Override
    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        Doctor saved = doctorRepository.save(DoctorMapper.toEntity(request));
        return DoctorMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DoctorResponse update(Long id, DoctorRequest request) {
        Doctor doctor = findDoctor(id);
        DoctorMapper.apply(request, doctor);
        return DoctorMapper.toResponse(doctorRepository.save(doctor));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Doctor doctor = findDoctor(id);
        if (appointmentRepository.existsByDoctorId(id)) {
            throw new ConflictException("Doctor " + id + " still has appointments and cannot be deleted");
        }
        doctorRepository.delete(doctor);
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor with id " + id + " was not found"));
    }
}
