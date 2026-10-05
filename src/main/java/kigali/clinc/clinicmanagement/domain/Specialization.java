package kigali.clinc.clinicmanagement.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(name = "specialization")
public class Specialization {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "name")
    private String name;
    @ManyToMany
    @JoinTable(name = "doctor_specialization",
        joinColumns = @JoinColumn(name = "specialization_id"),
        inverseJoinColumns = @JoinColumn(name = "doctor_id"))
    private List<Doctor> doctors = new ArrayList<>();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Doctor> getDoctors() { return doctors; }
    public void setDoctors(List<Doctor> doctors) { this.doctors = doctors; }
    public void addDoctor(Doctor doctor) {
        if (!doctors.contains(doctor)) doctors.add(doctor);
        if (!doctor.getSpecializations().contains(this)) doctor.getSpecializations().add(this);
    }
    public void removeDoctor(Doctor doctor) {
        doctors.remove(doctor);
        doctor.getSpecializations().remove(this);
    }
}
