package kigali.clinc.clinicmanagement.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;
import kigali.clinc.clinicmanagement.service.AppointmentService;
import kigali.clinc.clinicmanagement.service.DoctorService;

@RestController
@RequestMapping({"/api/appointments", "/api/appointment"})
public class AppointmentController {

    private final AppointmentService service;
    private final DoctorService doctorService;

    public AppointmentController(AppointmentService service, DoctorService doctorService) {
        this.service = service;
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Appointment> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable UUID id) {
        Appointment a = service.findById(id);
        if (a == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(a);
    }

    @GetMapping("/by-status")
    public List<Appointment> byStatus(@RequestParam AppointmentStatus status) {
        return service.findByStatus(status);
    }

    @GetMapping("/between")
    public List<Appointment> between(@RequestParam String start, @RequestParam String end) {
    
        return service.findBetween(LocalDate.parse(start), LocalDate.parse(end));
    }

    @GetMapping("/doctor/{doctorId}/pending")
    public List<Appointment> pending(@PathVariable UUID doctorId) {
        return service.pendingForDoctor(doctorId);
    }

    @GetMapping("/specialization/{name}")
    public List<Appointment> bySpecialization(@PathVariable String name) {
        return service.bySpecialization(name);
    }

    @GetMapping("/stats/by-status")
    public List<Object[]> statsByStatus() {
        return service.countByStatus();
    }

    @GetMapping("/page")
    public Page<Appointment> page(@RequestParam int page,
                                  @RequestParam int size,
                                  @RequestParam String sort) {

        String[] parts = sort.split(",", 2);
        Sort.Direction dir = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return service.page(PageRequest.of(page, size, Sort.by(dir, parts[0])));
    }

    @GetMapping("/doctor/{doctorId}")
    public Page<Appointment> doctorPage(@PathVariable UUID doctorId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return service.byDoctor(doctorId, PageRequest.of(page, size));
    }

    @GetMapping("/doctors/{doctorId}/agenda")
    public ResponseEntity<?> agenda(@PathVariable UUID doctorId, @RequestParam LocalDate date) {
        if (doctorService.findById(doctorId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The doctor with that id does not exist");
        }
        return ResponseEntity.ok(service.agendaForDoctor(doctorId, date));
    }

    @PostMapping({"", "/save"})
    public ResponseEntity<?> save(@RequestBody Appointment appointment) {
        if (appointment == null
                || appointment.getAppointmentDate() == null
                || appointment.getDoctor() == null
                || appointment.getDoctor().getId() == null
                || appointment.getPatient() == null
                || appointment.getPatient().getId() == null) {
            return ResponseEntity.badRequest().body("Invalid appointment data");
        }

        if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body("Appointment date cannot be in the past");
        }

        appointment.setStatus(AppointmentStatus.SCHEDULED);

        Optional<Appointment> saved = service.save(appointment);
        if (saved.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(saved.get());
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Doctor is already booked on that date");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestParam AppointmentStatus status) {
        String msg = service.updateStatus(id, status);

    
        if (msg.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.startsWith("Cannot change status")) {
            return ResponseEntity.badRequest().body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<?> reschedule(@PathVariable UUID id, @RequestParam LocalDate newDate) {
        String msg = service.reschedule(id, newDate);

        if (msg.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.equals("Doctor is already booked on that date")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }
        if (!msg.equals("Appointment rescheduled successfully")) {
            return ResponseEntity.badRequest().body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @PatchMapping("/cancel-day")
    public String cancelDay(@RequestParam UUID doctorId, @RequestParam LocalDate date) {
        return service.cancelDay(doctorId, date) + " appointments cancelled";
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Appointment appointment) {
        Appointment updated = service.update(id, appointment);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = service.delete(id);

        if (msg.equals("The appointment with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg.equals("That appointment has prescriptions, delete them first")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }
        return ResponseEntity.ok(msg);
    }

    @DeleteMapping("/cancelled-before")
    public String cancelledBefore(@RequestParam LocalDate date) {
        return service.deleteCancelledBefore(date) + " appointments deleted";
    }
}