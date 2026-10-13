package kigali.clinc.clinicmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;
import kigali.clinc.clinicmanagement.domain.Prescription;
import kigali.clinc.clinicmanagement.repository.AppointmentRepository;
import kigali.clinc.clinicmanagement.repository.PrescriptionRepository;

@Service
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                               AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Prescription> findByAppointment(UUID appointmentId) {
        return prescriptionRepository.findByAppointmentIdOrderByIssuedDateDesc(appointmentId);
    }

    @Transactional(readOnly = true)
    public List<Prescription> findByPatientSsNumber(String ssNumber) {
        return prescriptionRepository.findByPatientSsNumberOrderByIssuedDateDesc(ssNumber);
    }

    @Transactional(readOnly = true)
    public List<Object[]> topMedicines() {
        return prescriptionRepository.findTopMedicines();
    }

    public String save(UUID appointmentId, Prescription values) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }

        values.setId(null);
        values.setAppointment(appointment);
        values.setIssuedDate(LocalDate.now());
        prescriptionRepository.save(values);
        return "Prescription saved successfully";
    }

    public String update(UUID id, Prescription values) {
        Prescription existing = prescriptionRepository.findById(id).orElse(null);
        if (existing == null) {
            return "The prescription with that id does not exist";
        }

        existing.setMedicineName(values.getMedicineName());
        existing.setDosage(values.getDosage());
        existing.setDurationDays(values.getDurationDays());
        prescriptionRepository.save(existing);
        return "Prescription updated successfully";
    }

    public String delete(UUID id) {
        if (!prescriptionRepository.existsById(id)) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepository.deleteById(id);
        return "Prescription deleted successfully";
    }
}