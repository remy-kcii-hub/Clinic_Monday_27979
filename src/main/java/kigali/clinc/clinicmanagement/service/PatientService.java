package kigali.clinc.clinicmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;
import kigali.clinc.clinicmanagement.domain.Patient;
import kigali.clinc.clinicmanagement.repository.AppointmentRepository;
import kigali.clinc.clinicmanagement.repository.DoctorRepository;
import kigali.clinc.clinicmanagement.repository.PatientRepository;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public PatientService(PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository,
                          DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Patient findById(UUID id) {
        return patientRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Patient findBySsNumber(String ssNumber) {
        return patientRepository.findBySsNumber(ssNumber).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Patient> findByLastName(String name) {
        return patientRepository.findByLastNameIgnoreCaseOrderByFirstNameAsc(name);
    }

    @Transactional(readOnly = true)
    public boolean doctorExists(UUID id) {
        return doctorRepository.existsById(id);
    }

    @Transactional(readOnly = true)
    public List<Patient> findOfDoctor(UUID id) {
        return appointmentRepository.findPatientsOfDoctor(id);
    }

    @Transactional(readOnly = true)
    public List<Patient> frequent(long min) {
        return appointmentRepository.findFrequentPatients(min);
    }

    @Transactional(readOnly = true)
    public List<Appointment> upcomingAppointments(String ssNumber) {
        Patient patient = findBySsNumber(ssNumber);
        if (patient == null) {
            return List.of();
        }
        return appointmentRepository.findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                patient.getId(), LocalDate.now(),
                List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED));
    }

    public Patient create(Patient patient) {
        patient.setId(null);
        return patientRepository.save(patient);
    }

    public Patient update(UUID id, Patient values) {
        return patientRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(values.getFirstName());
                    existing.setLastName(values.getLastName());
                    existing.setSsNumber(values.getSsNumber());
                    existing.setDateOfBirth(values.getDateOfBirth());
                    return patientRepository.save(existing);
                })
                .orElse(null);
    }

    public boolean delete(UUID id) {
        if (!patientRepository.existsById(id)) {
            return false;
        }
        patientRepository.deleteById(id);
        return true;
    }
}