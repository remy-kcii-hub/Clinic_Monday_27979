package kigali.clinc.clinicmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Office;
import kigali.clinc.clinicmanagement.domain.Specialization;
import kigali.clinc.clinicmanagement.repository.DoctorRepository;
import kigali.clinc.clinicmanagement.repository.OfficeRepository;
import kigali.clinc.clinicmanagement.repository.SpecializationRepository;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;
    private final SpecializationRepository specializationRepository;

    public DoctorService(DoctorRepository doctorRepository,
                         OfficeRepository officeRepository,
                         SpecializationRepository specializationRepository) {
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
        this.specializationRepository = specializationRepository;
    }

    @Transactional(readOnly = true)
    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Doctor findById(UUID id) {
        return doctorRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Doctor> bySpecialization(String name) {
        return doctorRepository.findBySpecializationName(name);
    }

    @Transactional(readOnly = true)
    public List<Doctor> withoutOffice() {
        return doctorRepository.findWithoutOffice();
    }

    @Transactional(readOnly = true)
    public List<Doctor> searchByName(String name) {
        return doctorRepository.searchByName(name);
    }

    @Transactional(readOnly = true)
    public List<Object[]> workload(LocalDate start, LocalDate end) {
        return doctorRepository.findDoctorWorkload(start, end);
    }

    @Transactional(readOnly = true)
    public boolean hasSpecialization(UUID doctorId, UUID specializationId) {
        return doctorRepository.findById(doctorId)
                .map(d -> d.getSpecializations().stream()
                        .anyMatch(s -> s.getId().equals(specializationId)))
                .orElse(false);
    }

    public Doctor create(Doctor doctor, int officeNumber) {
        Office office = officeRepository.findByOfficeNumber(officeNumber);
        if (office == null) {
            return null;
        }
        doctor.setId(null);
        doctor.setOffice(office);
        return doctorRepository.save(doctor);
    }

    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }

        Specialization specialization = specializationRepository.findById(specializationId).orElse(null);
        if (specialization == null) {
            return "That specialization does not exist";
        }

        if (doctor.getSpecializations().stream().anyMatch(s -> s.getId().equals(specializationId))) {
            return "The doctor already has that specialization";
        }

        doctor.addSpecialization(specialization);
        doctorRepository.save(doctor);
        return "Specialization added to the doctor";
    }

    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }

        Specialization specialization = specializationRepository.findById(specializationId).orElse(null);
        if (specialization == null) {
            return "That specialization does not exist";
        }

        if (doctor.getSpecializations().stream().noneMatch(s -> s.getId().equals(specializationId))) {
            return "The doctor does not have that specialization";
        }

        doctor.removeSpecialization(specialization);
        doctorRepository.save(doctor);
        return "Specialization removed from the doctor";
    }

    public boolean officeExists(int officeNumber) {
        return officeRepository.existsByOfficeNumber(officeNumber);
    }

    public boolean officeTakenByOtherDoctor(int officeNumber, UUID doctorId) {
        return doctorRepository.existsByOfficeOfficeNumberAndIdNot(officeNumber, doctorId);
    }

    public String moveOffice(UUID doctorId, int officeNumber) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }

        Office office = officeRepository.findByOfficeNumber(officeNumber);
        if (office == null) {
            return "The office with that office number does not exist";
        }

        if (doctorRepository.existsByOfficeOfficeNumberAndIdNot(officeNumber, doctorId)) {
            return "That office is taken by other doctor";
        }

        doctor.setOffice(office);
        doctorRepository.save(doctor);
        return "Office changed successfully";
    }

    public Doctor update(UUID id, Doctor values) {
        return doctorRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(values.getFirstName());
                    existing.setLastName(values.getLastName());
                    existing.setDateOfBirth(values.getDateOfBirth());
                    existing.setOffice(values.getOffice() == null
                            ? null
                            : officeRepository.findById(values.getOffice().getId()).orElse(null));
                    return doctorRepository.save(existing);
                })
                .orElse(null);
    }

    public boolean delete(UUID id) {
        if (!doctorRepository.existsById(id)) {
            return false;
        }
        doctorRepository.deleteById(id);
        return true;
    }
}