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
import kigali.clinc.clinicmanagement.repository.PrescriptionRepository;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository,
                              PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Transactional(readOnly = true)
    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Appointment findById(UUID id) {
        return appointmentRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean existsById(UUID id) {
        return appointmentRepository.existsById(id);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findBetween(LocalDate start, LocalDate end) {
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    @Transactional(readOnly = true)
    public List<Appointment> pendingForDoctor(UUID id) {
        return appointmentRepository.findByDoctorIdAndStatusOrderByAppointmentDateAsc(id, AppointmentStatus.PENDING);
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

    @Transactional(readOnly = true)
    public List<Appointment> agendaForDoctor(UUID doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
                doctorId, date, AppointmentStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<Appointment> upcomingForPatient(String ssNumber) {
        if (ssNumber == null) {
            return List.of();
        }
        return patientRepository.findBySsNumber(ssNumber)
                .map(p -> appointmentRepository.findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                        p.getId(), LocalDate.now(),
                        List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED)))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public boolean doctorBookedOnDate(UUID doctorId, LocalDate date, UUID excludeAppointmentId) {
        return appointmentRepository.existsByDoctorIdAndAppointmentDateAndStatusNotAndIdNot(
                doctorId, date, AppointmentStatus.CANCELLED, excludeAppointmentId);
    }

    public Optional<Appointment> save(Appointment values) {
        UUID doctorId = values.getDoctor() == null ? null : values.getDoctor().getId();
        UUID patientId = values.getPatient() == null ? null : values.getPatient().getId();

        if (doctorId == null || patientId == null || values.getAppointmentDate() == null) {
            return Optional.empty();
        }
        if (values.getAppointmentDate().isBefore(LocalDate.now())) {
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
        values.setStatus(AppointmentStatus.SCHEDULED);

        return Optional.of(appointmentRepository.save(values));
    }

    public Appointment update(UUID id, Appointment values) {
        return appointmentRepository.findById(id)
                .map(existing -> {
                    UUID doctorId = values.getDoctor() == null ? null : values.getDoctor().getId();
                    UUID patientId = values.getPatient() == null ? null : values.getPatient().getId();

                    if (doctorId == null || patientId == null || values.getAppointmentDate() == null) {
                        return null;
                    }

                    Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
                    Patient patient = patientRepository.findById(patientId).orElse(null);
                    if (doctor == null || patient == null) {
                        return null;
                    }

                    boolean changed = !existing.getDoctor().getId().equals(doctorId)
                            || !existing.getPatient().getId().equals(patientId)
                            || !existing.getAppointmentDate().equals(values.getAppointmentDate());

                    if (changed && appointmentRepository.existsByDoctorIdAndAppointmentDateAndStatusNot(
                            doctorId, values.getAppointmentDate(), AppointmentStatus.CANCELLED)) {
                        return null;
                    }

                    existing.setDoctor(doctor);
                    existing.setPatient(patient);
                    existing.setAppointmentDate(values.getAppointmentDate());
                    existing.setReason(values.getReason());
                    return appointmentRepository.save(existing);
                })
                .orElse(null);
    }

    public String updateStatus(UUID id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }

        AppointmentStatus current = appointment.getStatus();
        boolean allowed = (current == AppointmentStatus.SCHEDULED
                && (status == AppointmentStatus.CONFIRMED || status == AppointmentStatus.CANCELLED))
                || (current == AppointmentStatus.CONFIRMED
                && (status == AppointmentStatus.COMPLETED || status == AppointmentStatus.CANCELLED));

        if (!allowed) {
            return "Cannot change status from " + current + " to " + status;
        }

        appointment.setStatus(status);
        appointmentRepository.save(appointment);
        return "Appointment status updated successfully";
    }

    public String reschedule(UUID id, LocalDate newDate) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointment.getStatus() + " appointment cannot be rescheduled";
        }
        if (newDate.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (doctorBookedOnDate(appointment.getDoctor().getId(), newDate, id)) {
            return "Doctor is already booked on that date";
        }

        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);
        return "Appointment rescheduled successfully";
    }

    public String delete(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            return "The appointment with that id does not exist";
        }
        if (prescriptionRepository.existsByAppointmentId(id)) {
            return "That appointment has prescriptions, delete them first";
        }
        appointmentRepository.deleteById(id);
        return "Appointment deleted successfully";
    }

    public int cancelDay(UUID doctorId, LocalDate date) {
        return appointmentRepository.cancelDay(doctorId, date);
    }

    public int deleteCancelledBefore(LocalDate date) {
        return appointmentRepository.deleteCancelledBefore(date);
    }
}