package com.clinic.application.service;

import com.clinic.application.contract.PatientService;
import com.clinic.application.dto.PatientRequest;
import com.clinic.application.dto.PatientResponse;
import com.clinic.application.mapper.PatientMapper;
import com.clinic.domain.contract.AppointmentRepository;
import com.clinic.domain.contract.PatientRepository;
import com.clinic.domain.entity.Patient;
import com.clinic.domain.exception.ConflictException;
import com.clinic.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientServiceImpl(PatientRepository patientRepository, AppointmentRepository appointmentRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public List<PatientResponse> getAll() {
        return patientRepository.findAll().stream().map(PatientMapper::toResponse).toList();
    }

    @Override
    public PatientResponse getById(Long id) {
        return PatientMapper.toResponse(findPatient(id));
    }

    @Override
    @Transactional
    public PatientResponse create(PatientRequest request) {
        if (patientRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("Phone " + request.getPhone() + " is already used by another patient");
        }
        Patient saved = patientRepository.save(PatientMapper.toEntity(request));
        return PatientMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = findPatient(id);
        if (patientRepository.existsByPhoneAndIdNot(request.getPhone(), id)) {
            throw new ConflictException("Phone " + request.getPhone() + " is already used by another patient");
        }
        PatientMapper.apply(request, patient);
        return PatientMapper.toResponse(patientRepository.save(patient));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Patient patient = findPatient(id);
        if (appointmentRepository.existsByPatientId(id)) {
            throw new ConflictException("Patient " + id + " still has appointments and cannot be deleted");
        }
        patientRepository.delete(patient);
    }

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient with id " + id + " was not found"));
    }
}
