package kigali.clinc.clinicmanagement.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinc.clinicmanagement.domain.Prescription;
import kigali.clinc.clinicmanagement.service.AppointmentService;
import kigali.clinc.clinicmanagement.service.PrescriptionService;

@RestController
@RequestMapping({"/api/prescriptions", "/api/prescription"})
public class PrescriptionController {

    private final PrescriptionService service;
    private final AppointmentService appointmentService;

    public PrescriptionController(PrescriptionService service,
                                  AppointmentService appointmentService) {
        this.service = service;
        this.appointmentService = appointmentService;
    }

    @PostMapping({"", "/save"})
    public ResponseEntity<?> save(@RequestParam UUID appointmentId,
                                  @RequestBody Prescription prescription) {
        String msg = service.save(appointmentId, prescription);

        if (msg.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.equals("Prescriptions are only for COMPLETED appointments")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(msg);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(msg);
    }

    @GetMapping("/stats/top-medicines")
    public List<Object[]> topMedicines() {
        return service.topMedicines();
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> byAppointment(@PathVariable UUID appointmentId) {
        if (!appointmentService.existsById(appointmentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The appointment with that id does not exist");
        }
        return ResponseEntity.ok(service.findByAppointment(appointmentId));
    }

    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<?> byPatient(@PathVariable String ssNumber) {
        return ResponseEntity.ok(service.findByPatientSsNumber(ssNumber));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Prescription prescription) {
        String msg = service.update(id, prescription);

        if (msg.equals("The prescription with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = service.delete(id);

        if (msg.equals("The prescription with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        return ResponseEntity.ok(msg);
    }
}