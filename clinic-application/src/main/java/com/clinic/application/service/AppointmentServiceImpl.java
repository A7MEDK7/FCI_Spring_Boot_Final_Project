package com.clinic.application.service;

import com.clinic.application.contract.AppointmentService;
import com.clinic.application.dto.AppointmentRequest;
import com.clinic.application.dto.AppointmentResponse;
import com.clinic.application.mapper.AppointmentMapper;
import com.clinic.domain.contract.AppointmentRepository;
import com.clinic.domain.contract.DoctorRepository;
import com.clinic.domain.contract.PatientRepository;
import com.clinic.domain.entity.Appointment;
import com.clinic.domain.entity.Doctor;
import com.clinic.domain.entity.Patient;
import com.clinic.domain.enums.AppointmentStatus;
import com.clinic.domain.exception.ConflictException;
import com.clinic.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AppointmentServiceImpl implements AppointmentService {

    private static final int MAX_APPOINTMENTS_PER_DAY = 8;

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  DoctorRepository doctorRepository,
                                  PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    public List<AppointmentResponse> getAll() {
        return appointmentRepository.findAll().stream().map(AppointmentMapper::toResponse).toList();
    }

    @Override
    public AppointmentResponse getById(Long id) {
        return AppointmentMapper.toResponse(findAppointment(id));
    }

    @Override
    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        Doctor doctor = findDoctor(request.getDoctorId());
        Patient patient = findPatient(request.getPatientId());
        checkSlot(doctor.getId(), patient.getId(), request.getStartsAt(), null);

        Appointment appointment = new Appointment(doctor, patient, request.getStartsAt(), request.getReason());
        appointment.setStatus(AppointmentStatus.BOOKED);
        return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional
    public AppointmentResponse update(Long id, AppointmentRequest request) {
        Appointment appointment = findAppointment(id);
        requireEditable(appointment);
        Doctor doctor = findDoctor(request.getDoctorId());
        Patient patient = findPatient(request.getPatientId());
        checkSlot(doctor.getId(), patient.getId(), request.getStartsAt(), id);

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStartsAt(request.getStartsAt());
        appointment.setReason(request.getReason());
        return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Appointment appointment = findAppointment(id);
        requireNotBooked(appointment);
        appointmentRepository.delete(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = findAppointment(id);
        requireBooked(appointment, "cancelled");
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional
    public AppointmentResponse markAsDone(Long id) {
        Appointment appointment = findAppointment(id);
        requireBooked(appointment, "closed");
        appointment.setStatus(AppointmentStatus.DONE);
        return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public List<AppointmentResponse> getByDoctor(Long doctorId) {
        findDoctor(doctorId);
        return appointmentRepository.findByDoctorId(doctorId).stream().map(AppointmentMapper::toResponse).toList();
    }

    @Override
    public List<AppointmentResponse> getByPatient(Long patientId) {
        findPatient(patientId);
        return appointmentRepository.findByPatientId(patientId).stream().map(AppointmentMapper::toResponse).toList();
    }

    /**
     * Rule checks that apply both when booking a new appointment and when an existing one is moved.
     * currentId is the appointment being edited (null on create) so it is not counted against itself.
     */
    private void checkSlot(Long doctorId, Long patientId, LocalDateTime startsAt, Long currentId) {
        boolean doctorBusy = currentId == null
                ? appointmentRepository.existsByDoctorIdAndStartsAt(doctorId, startsAt)
                : appointmentRepository.existsByDoctorIdAndStartsAtAndIdNot(doctorId, startsAt, currentId);
        if (doctorBusy) {
            throw new ConflictException("Doctor " + doctorId + " already has an appointment at " + startsAt);
        }

        boolean patientBusy = currentId == null
                ? appointmentRepository.existsByPatientIdAndStartsAt(patientId, startsAt)
                : appointmentRepository.existsByPatientIdAndStartsAtAndIdNot(patientId, startsAt, currentId);
        if (patientBusy) {
            throw new ConflictException("Patient " + patientId + " already has an appointment at " + startsAt);
        }

        LocalDate day = startsAt.toLocalDate();
        LocalDateTime dayStart = day.atStartOfDay();
        LocalDateTime dayEnd = day.atTime(LocalTime.MAX);
        long bookedThatDay = currentId == null
                ? appointmentRepository.countByDoctorIdAndStartsAtBetween(doctorId, dayStart, dayEnd)
                : appointmentRepository.countByDoctorIdAndStartsAtBetweenAndIdNot(doctorId, dayStart, dayEnd, currentId);
        if (bookedThatDay >= MAX_APPOINTMENTS_PER_DAY) {
            throw new ConflictException("Doctor " + doctorId + " already has " + MAX_APPOINTMENTS_PER_DAY
                    + " appointments on " + day + " and cannot take another one");
        }
    }

    /**
     * A finished appointment is a historical record: what happened already happened, so its doctor,
     * patient, time and reason are frozen and the row can only be deleted. A cancelled appointment
     * stays editable because that visit never took place and its slot may still need fixing.
     */
    private void requireEditable(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.DONE) {
            throw new ConflictException("Appointment " + appointment.getId()
                    + " is DONE and cannot be edited; a finished appointment is a historical record");
        }
    }

    /**
     * A booked appointment still holds a slot a real visit is expected to fill, so it leaves the
     * calendar by being cancelled or closed first. A cancelled or finished appointment can be deleted.
     */
    private void requireNotBooked(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.BOOKED) {
            throw new ConflictException("Appointment " + appointment.getId()
                    + " is BOOKED and cannot be deleted; cancel it or mark it as done first");
        }
    }

    private void requireBooked(Appointment appointment, String action) {
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ConflictException("Appointment " + appointment.getId() + " is " + appointment.getStatus()
                    + " and cannot be " + action + "; only BOOKED appointments can be " + action);
        }
    }

    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment with id " + id + " was not found"));
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor with id " + id + " was not found"));
    }

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient with id " + id + " was not found"));
    }
}
