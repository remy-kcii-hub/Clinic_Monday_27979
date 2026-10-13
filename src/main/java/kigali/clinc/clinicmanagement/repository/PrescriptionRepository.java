package kigali.clinc.clinicmanagement.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinc.clinicmanagement.domain.Prescription;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    List<Prescription> findByAppointmentIdOrderByIssuedDateDesc(UUID appointmentId);

    boolean existsByAppointmentId(UUID appointmentId);

    @Query("select p from Prescription p where p.appointment.patient.ssNumber = :ssNumber order by p.issuedDate desc")
    List<Prescription> findByPatientSsNumberOrderByIssuedDateDesc(@Param("ssNumber") String ssNumber);

    @Query("select p.medicineName, count(p) from Prescription p group by p.medicineName order by count(p) desc")
    List<Object[]> findTopMedicines();
}