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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;
import kigali.clinc.clinicmanagement.domain.Doctor;
import kigali.clinc.clinicmanagement.domain.Patient;
import kigali.clinc.clinicmanagement.service.AppointmentService;
import kigali.clinc.clinicmanagement.service.DoctorService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;
    private final DoctorService doctorService;

    public AppointmentController(AppointmentService service,
                                 DoctorService doctorService) {
        this.service = service;
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Appointment> all() {
        return service.findAll();
    }

    @GetMapping("/by-status")
    public List<Appointment> byStatus(@RequestParam AppointmentStatus status) {
        return service.findByStatus(status);
    }

    @GetMapping("/between")
    public List<Appointment> between(@RequestParam String start,
                                     @RequestParam String end) {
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
        Sort.Direction direction = parts.length > 1
                && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return service.page(PageRequest.of(page, size, Sort.by(direction, parts[0])));
    }

    @GetMapping("/doctor/{doctorId}")
    public Page<Appointment> doctorPage(@PathVariable UUID doctorId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return service.byDoctor(doctorId, PageRequest.of(page, size));
    }

    @PostMapping({"", "/save"})
    public ResponseEntity<?> save(@RequestBody AppointmentRequest request) {
        Appointment appointment = new Appointment();

        Doctor doctor = new Doctor();
        doctor.setId(request.doctorId());

        Patient patient = new Patient();
        patient.setId(request.patientId());

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setReason(request.reason());
        appointment.setStatus(request.status());

        Optional<Appointment> result = service.save(appointment);
        return result.<ResponseEntity<?>>map(
                        saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Doctor is already booked on that date"));
    }

    @PatchMapping("/cancel-day")
    public String cancelDay(@RequestParam UUID doctorId,
                            @RequestParam LocalDate date) {
        return service.cancelDay(doctorId, date) + " appointments cancelled";
    }

    @DeleteMapping("/cancelled-before")
    public String cancelledBefore(@RequestParam LocalDate date) {
        return service.deleteCancelledBefore(date) + " appointments deleted";
    }

    public record AppointmentRequest(
            UUID doctorId,
            UUID patientId,
            LocalDate appointmentDate,
            String reason,
            AppointmentStatus status) {
    }
}