package kigali.clinc.clinicmanagement.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import kigali.clinc.clinicmanagement.domain.Office;

@Repository
public interface OfficeRepository extends JpaRepository<Office, UUID> {

    Office findByOfficeNumber(int officeNumber);

    Optional<Office> findByNameAndOfficeNumber(String name, int officeNumber);

    boolean existsByOfficeNumber(int officeNumber);

    boolean existsByOfficeNumberAndIdNot(int officeNumber, UUID id);

    @Query("select o from Office o where not exists " +
            "(select d from Doctor d where d.office = o) order by o.officeNumber asc")
    List<Office> findFreeOffices();

    long countByDoctorIsNull();
}