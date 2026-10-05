package kigali.clinc.clinicmanagement.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Office;
import kigali.clinc.clinicmanagement.repository.DoctorRepository;
import kigali.clinc.clinicmanagement.repository.OfficeRepository;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;

    @Autowired
    public DoctorService(DoctorRepository doctorRepository,
                         OfficeRepository officeRepository) {
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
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

    public Doctor create(Doctor doctor, int officeNumber) {
        Office office = officeRepository.findByOfficeNumber(officeNumber);
        if (office == null) {
            return null;
        }
        doctor.setId(null);
        doctor.setOffice(office);
        return doctorRepository.save(doctor);
    }

    public Doctor update(UUID id, Doctor values) {
        return doctorRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(values.getFirstName());
                    existing.setLastName(values.getLastName());
                    existing.setDateOfBirth(values.getDateOfBirth());
                    existing.setOffice(values.getOffice() == null
                            ? null
                            : officeRepository.findById(values.getOffice().getId())
                                    .orElse(null));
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