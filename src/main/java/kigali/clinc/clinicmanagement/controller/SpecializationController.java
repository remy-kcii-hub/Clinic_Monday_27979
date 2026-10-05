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
import org.springframework.web.bind.annotation.RestController;

import kigali.clinc.clinicmanagement.domain.Specialization;
import kigali.clinc.clinicmanagement.service.SpecializationService;

@RestController
@RequestMapping({"/api/specializations", "/api/specialisations"})
public class SpecializationController {

    private final SpecializationService service;

    public SpecializationController(SpecializationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<?> all() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/unused")
    public ResponseEntity<?> unused() {
        return ResponseEntity.ok(service.unused());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable UUID id) {
        Specialization specialization = service.findById(id);
        return specialization == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(specialization);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Specialization specialization) {
        Specialization created = service.create(specialization);
        return created == null
                ? ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Specialization already exists")
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{specializationId}/doctors/{doctorId}")
    public ResponseEntity<?> assignDoctor(@PathVariable UUID specializationId,
                                          @PathVariable UUID doctorId) {
        Specialization updated = service.assignDoctor(specializationId, doctorId);
        return updated == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id,
                                    @RequestBody Specialization specialization) {
        Specialization updated = service.update(id, specialization);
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