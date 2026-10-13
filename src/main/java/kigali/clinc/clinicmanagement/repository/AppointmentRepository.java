package kigali.clinc.clinicmanagement.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinc.clinicmanagement.domain.Appointment;
import kigali.clinc.clinicmanagement.domain.AppointmentStatus;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByDoctorIdAndStatusOrderByAppointmentDateAsc(UUID doctorId, AppointmentStatus status);

    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(LocalDate start, LocalDate end);

    boolean existsByDoctorIdAndAppointmentDateAndStatusNot(UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

    boolean existsByDoctorIdAndAppointmentDateAndStatusNotAndIdNot(UUID doctorId, LocalDate appointmentDate, AppointmentStatus status, UUID id);

    List<Appointment> findByDoctorIdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

    long countByAppointmentDate(LocalDate appointmentDate);

    long countByStatus(AppointmentStatus status);

    List<Appointment> findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            UUID patientId, LocalDate date, List<AppointmentStatus> statuses);

    @Query("select a from Appointment a join a.doctor d join d.specializations s " +
            "where lower(s.name) = lower(:specializationName) order by a.appointmentDate asc")
    List<Appointment> findByDoctorSpecialization(@Param("specializationName") String specializationName);

    @Query("select distinct p from Patient p join p.appointments a where a.doctor.id = :doctorId")
    List<kigali.clinc.clinicmanagement.domain.Patient> findPatientsOfDoctor(@Param("doctorId") UUID doctorId);

    @Query("select a.status, count(a) from Appointment a group by a.status")
    List<Object[]> countByStatus();

    @Query("select p from Patient p join p.appointments a group by p.id, p.firstName, p.lastName, p.dateOfBirth " +
            "having count(a) >= :minimum order by count(a) desc")
    List<kigali.clinc.clinicmanagement.domain.Patient> findFrequentPatients(@Param("minimum") long minimum);

    @Query("select o.name, o.officeNumber, count(a) from Appointment a join a.doctor d join d.office o " +
            "group by o.id, o.name, o.officeNumber order by count(a) desc")
    List<Object[]> findBusiestOffice(Pageable pageable);

    @Modifying
    @Query("update Appointment a set a.status = kigali.clinc.clinicmanagement.domain.AppointmentStatus.CANCELLED " +
            "where a.doctor.id = :doctorId and a.appointmentDate = :date " +
            "and a.status <> kigali.clinc.clinicmanagement.domain.AppointmentStatus.COMPLETED")
    int cancelDay(@Param("doctorId") UUID doctorId, @Param("date") LocalDate date);

    Page<Appointment> findByDoctorIdOrderByAppointmentDateAsc(UUID doctorId, Pageable pageable);

    @Query("select a from Appointment a")
    Page<Appointment> findAppointmentPage(Pageable pageable);

    @Modifying
    @Query("delete from Appointment a where a.status = kigali.clinc.clinicmanagement.domain.AppointmentStatus.CANCELLED " +
            "and a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("date") LocalDate date);
}