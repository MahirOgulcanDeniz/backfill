package com.backfill.catalog;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface DentistRepository extends JpaRepository<Dentist, Long> {

    @EntityGraph(attributePaths = "treatments")
    List<Dentist> findAllByOrderByFullName();

    @Query("""
            select d from Dentist d join d.treatments t
            where d.active = true and t.active = true and t.id = :treatmentId
            order by d.fullName""")
    List<Dentist> findActiveOffering(Long treatmentId);

    /**
     * Every change to a dentist's calendar takes this lock first, so bookings,
     * cancellations, offers and schedule edits for one dentist run one at a time.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Dentist d where d.id = :id")
    Optional<Dentist> findByIdForUpdate(Long id);
}
