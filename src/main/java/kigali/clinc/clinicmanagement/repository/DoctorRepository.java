package kigali.clinc.clinicmanagement.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinc.clinicmanagement.domain.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    List<Doctor> findByLastName(String lastName);

    @Query("select distinct d from Doctor d join d.specializations s where lower(s.name) = lower(:name)")
    List<Doctor> findBySpecializationName(@Param("name") String name);

    @Query("select d from Doctor d where d.office is null order by d.lastName asc")
    List<Doctor> findWithoutOffice();

    @Query("select d from Doctor d where lower(d.firstName) like lower(concat('%', :name, '%')) " +
            "or lower(d.lastName) like lower(concat('%', :name, '%')) order by d.lastName asc")
    List<Doctor> searchByName(@Param("name") String name);

    @Query("select d.firstName, d.lastName, count(a) from Doctor d join d.appointments a " +
            "where a.status = kigali.clinc.clinicmanagement.domain.AppointmentStatus.COMPLETED " +
            "and a.appointmentDate between :start and :end " +
            "group by d.id, d.firstName, d.lastName order by count(a) desc")
    List<Object[]> findDoctorWorkload(@Param("start") LocalDate start,
                                      @Param("end") LocalDate end);

    boolean existsByOfficeOfficeNumber(int officeNumber);

    List<Doctor> findByOfficeOfficeNumber(int officeNumber);

    boolean existsByOfficeOfficeNumberAndIdNot(int officeNumber, UUID id);
}