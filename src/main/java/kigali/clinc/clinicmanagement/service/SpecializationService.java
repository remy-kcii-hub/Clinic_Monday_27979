package kigali.clinc.clinicmanagement.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Specialization;
import kigali.clinc.clinicmanagement.repository.DoctorRepository;
import kigali.clinc.clinicmanagement.repository.SpecializationRepository;

@Service
@Transactional
public class SpecializationService {

    private final SpecializationRepository specializationRepository;
    private final DoctorRepository doctorRepository;

    public SpecializationService(SpecializationRepository specializationRepository,
                                 DoctorRepository doctorRepository) {
        this.specializationRepository = specializationRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public List<Specialization> findAll() {
        return specializationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Specialization findById(UUID id) {
        return specializationRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Specialization> unused() {
        return specializationRepository.findUnused();
    }

    public Specialization create(Specialization values) {
        if (values.getName() == null
                || specializationRepository.existsByNameIgnoreCase(values.getName())) {
            return null;
        }
        Specialization specialization = new Specialization();
        specialization.setName(values.getName());
        return specializationRepository.save(specialization);
    }

    public Specialization update(UUID id, Specialization values) {
        return specializationRepository.findById(id)
                .map(existing -> {
                    if (values.getName() == null
                            || specializationRepository.existsByNameIgnoreCaseAndIdNot(
                                    values.getName(), id)) {
                        return null;
                    }
                    existing.setName(values.getName());
                    return specializationRepository.save(existing);
                })
                .orElse(null);
    }

    public boolean delete(UUID id) {
        if (!specializationRepository.existsById(id)) {
            return false;
        }
        specializationRepository.deleteById(id);
        return true;
    }

    public Specialization assignDoctor(UUID specializationId, UUID doctorId) {
        Specialization specialization = specializationRepository
                .findById(specializationId).orElse(null);
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (specialization == null || doctor == null) {
            return null;
        }
        specialization.addDoctor(doctor);
        return specializationRepository.save(specialization);
    }
}