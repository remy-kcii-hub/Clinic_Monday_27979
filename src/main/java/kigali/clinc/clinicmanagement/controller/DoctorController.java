package kigali.clinc.clinicmanagement.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Specialization;
import kigali.clinc.clinicmanagement.service.AppointmentService;
import kigali.clinc.clinicmanagement.service.DoctorService;
import kigali.clinc.clinicmanagement.service.SpecializationService;

@RestController
@RequestMapping({"/api/doctors", "/api/doctor"})
public class DoctorController {

    private final DoctorService service;
    private final SpecializationService specializationService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService service,
                            SpecializationService specializationService,
                            AppointmentService appointmentService) {
        this.service = service;
        this.specializationService = specializationService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<?> all() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<?> bySpecialization(@RequestParam String name) {
        return ResponseEntity.ok(service.bySpecialization(name));
    }

    @GetMapping("/without-office")
    public ResponseEntity<?> withoutOffice() {
        return ResponseEntity.ok(service.withoutOffice());
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String name) {
        return ResponseEntity.ok(service.searchByName(name));
    }

    @GetMapping("/workload")
    public ResponseEntity<?> workload(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return ResponseEntity.ok(service.workload(start, end));
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> agenda(@PathVariable UUID doctorId, @RequestParam LocalDate date) {
        if (service.findById(doctorId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }
        return ResponseEntity.ok(appointmentService.agendaForDoctor(doctorId, date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable UUID id) {
        Doctor doctor = service.findById(id);
        return doctor == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(doctor);
    }

    @PostMapping
    public ResponseEntity<Doctor> create(@RequestBody Doctor doctor, @RequestParam int officeNumber) {
        Doctor created = service.create(doctor, officeNumber);
        return created == null
                ? ResponseEntity.status(HttpStatus.NOT_FOUND).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Doctor doctor) {
        Doctor updated = service.update(id, doctor);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(@PathVariable UUID doctorId,
                                               @PathVariable UUID specializationId) {
        Doctor doctor = service.findById(doctorId);
        if (doctor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        Specialization spec = specializationService.findById(specializationId);
        if (spec == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("That specialization does not exist");
        }

        if (service.hasSpecialization(doctorId, specializationId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("The doctor already has that specialization");
        }

        String msg = service.addSpecialization(doctorId, specializationId);
        if (msg.equals("The doctor with that id does not exist")
                || msg.equals("That specialization does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.equals("The doctor already has that specialization")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(@PathVariable UUID doctorId,
                                                  @PathVariable UUID specializationId) {
        Doctor doctor = service.findById(doctorId);
        if (doctor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        Specialization spec = specializationService.findById(specializationId);
        if (spec == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("That specialization does not exist");
        }

        String msg = service.removeSpecialization(doctorId, specializationId);
        if (msg.equals("The doctor with that id does not exist")
                || msg.equals("That specialization does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.equals("The doctor does not have that specialization")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<?> moveOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        Doctor doctor = service.findById(doctorId);
        if (doctor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }

        if (!service.officeExists(officeNumber)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The office with that office number does not exist");
        }

        if (service.officeTakenByOtherDoctor(officeNumber, doctorId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("That office is taken by other doctor");
        }

        String msg = service.moveOffice(doctorId, officeNumber);
        if (msg.equals("Office changed successfully")) {
            return ResponseEntity.ok(msg);
        }
        if (msg.equals("That office is taken by other doctor")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        return service.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}