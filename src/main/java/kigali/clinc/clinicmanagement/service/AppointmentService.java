package kigali.clinc.clinicmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;
import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Patient;
import kigali.clinc.clinicmanagement.repository.AppointmentRepository;
import kigali.clinc.clinicmanagement.repository.DoctorRepository;
import kigali.clinc.clinicmanagement.repository.PatientRepository;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findBetween(LocalDate start, LocalDate end) {
        return appointmentRepository
                .findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    @Transactional(readOnly = true)
    public List<Appointment> pendingForDoctor(UUID id) {
        return appointmentRepository.findByDoctorIdAndStatusOrderByAppointmentDateAsc(
                id, AppointmentStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<Appointment> bySpecialization(String name) {
        return appointmentRepository.findByDoctorSpecialization(name);
    }

    @Transactional(readOnly = true)
    public List<Object[]> countByStatus() {
        return appointmentRepository.countByStatus();
    }

    @Transactional(readOnly = true)
    public Page<Appointment> page(Pageable pageable) {
        return appointmentRepository.findAppointmentPage(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> byDoctor(UUID id, Pageable pageable) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateAsc(id, pageable);
    }

    public Optional<Appointment> save(Appointment values) {
        UUID doctorId = values.getDoctor() == null ? null : values.getDoctor().getId();
        UUID patientId = values.getPatient() == null ? null : values.getPatient().getId();

        if (doctorId == null || patientId == null || values.getAppointmentDate() == null) {
            return Optional.empty();
        }

        if (appointmentRepository.existsByDoctorIdAndAppointmentDateAndStatusNot(
                doctorId, values.getAppointmentDate(), AppointmentStatus.CANCELLED)) {
            return Optional.empty();
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (doctor == null || patient == null) {
            return Optional.empty();
        }

        values.setId(null);
        values.setDoctor(doctor);
        values.setPatient(patient);
        if (values.getStatus() == null) {
            values.setStatus(AppointmentStatus.PENDING);
        }

        return Optional.of(appointmentRepository.save(values));
    }

    public int cancelDay(UUID doctorId, LocalDate date) {
        return appointmentRepository.cancelDay(doctorId, date);
    }

    public int deleteCancelledBefore(LocalDate date) {
        return appointmentRepository.deleteCancelledBefore(date);
    }
}