package com.backfill.schedule;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TimeOffRepository extends JpaRepository<TimeOff, Long> {

    @Query("""
            select t from TimeOff t
            where t.dentistId = :dentistId and t.startsAt < :end and t.endsAt > :start
            order by t.startsAt""")
    List<TimeOff> findOverlapping(Long dentistId, Instant start, Instant end);

    List<TimeOff> findByDentistIdAndEndsAtAfterOrderByStartsAt(Long dentistId, Instant after);

    Optional<TimeOff> findByIdAndDentistId(Long id, Long dentistId);
}
