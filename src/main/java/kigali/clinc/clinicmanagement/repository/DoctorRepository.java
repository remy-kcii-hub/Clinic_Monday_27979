package kigali.clinc.clinicmanagement.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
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
}
