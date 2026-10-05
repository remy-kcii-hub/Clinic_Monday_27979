package kigali.clinc.clinicmanagement.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.service.DoctorService;

@RestController
@RequestMapping({"/api/doctors", "/api/doctor"})
public class DoctorController {

    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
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

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable UUID id) {
        Doctor doctor = service.findById(id);
        return doctor == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(doctor);
    }

    @PostMapping
    public ResponseEntity<Doctor> create(@RequestBody Doctor doctor,
                                         @RequestParam int officeNumber) {
        Doctor created = service.create(doctor, officeNumber);
        return created == null
                ? ResponseEntity.status(HttpStatus.NOT_FOUND).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id,
                                    @RequestBody Doctor doctor) {
        Doctor updated = service.update(id, doctor);
        return updated == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        return service.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}