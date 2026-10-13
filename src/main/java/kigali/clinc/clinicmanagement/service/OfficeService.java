package kigali.clinc.clinicmanagement.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinc.clinicmanagement.domain.Office;
import kigali.clinc.clinicmanagement.repository.AppointmentRepository;
import kigali.clinc.clinicmanagement.repository.OfficeRepository;

@Service
@Transactional
public class OfficeService {

    private final OfficeRepository officeRepository;
    private final AppointmentRepository appointmentRepository;

    public OfficeService(OfficeRepository officeRepository,
                         AppointmentRepository appointmentRepository) {
        this.officeRepository = officeRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Office> findAll() {
        return officeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Office findById(UUID id) {
        return officeRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Office> freeOffices() {
        return officeRepository.findFreeOffices();
    }

    @Transactional(readOnly = true)
    public Optional<Object[]> busiest() {
        return appointmentRepository
                .findBusiestOffice(PageRequest.of(0, 1))
                .stream()
                .findFirst();
    }

    public Office create(Office office) {
        if (officeRepository.existsByOfficeNumber(office.getOfficeNumber())) {
            return null;
        }
        office.setId(null);
        return officeRepository.save(office);
    }

    public Office update(UUID id, Office updated) {
        return officeRepository.findById(id)
                .map(existing -> {
                    if (officeRepository.existsByOfficeNumberAndIdNot(updated.getOfficeNumber(), id)) {
                        return null;
                    }
                    existing.setName(updated.getName());
                    existing.setOfficeNumber(updated.getOfficeNumber());
                    return officeRepository.save(existing);
                })
                .orElse(null);
    }

    public boolean delete(UUID id) {
        if (!officeRepository.existsById(id)) {
            return false;
        }
        officeRepository.deleteById(id);
        return true;
    }

    public String saveOffice(Office office) {
        Office saved = create(office);
        if (saved == null) {
            return "Office with that number " + office.getOfficeNumber() + " already exists";
        }
        return "Office is saved Successfully";
    }
}