package com.backfill.appointment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Looks up the row to lock without loading the appointment, which could be stale once the lock is held. */
    @Query("select a.dentist.id from Appointment a where a.id = :id")
    Optional<Long> findDentistId(Long id);

    @Query("select a.dentist.id from Appointment a where a.id = :id and a.patient.id = :patientId")
    Optional<Long> findDentistIdOfPatient(Long id, Long patientId);

    @Query("""
            select count(a) > 0 from Appointment a
            where a.dentist.id = :dentistId and a.status in (HELD, BOOKED)
              and a.startsAt < :end and a.endsAt > :start""")
    boolean dentistHasActive(Long dentistId, Instant start, Instant end);

    @Query("""
            select count(a) > 0 from Appointment a
            where a.patient.id = :patientId and a.status in (HELD, BOOKED)
              and a.startsAt < :end and a.endsAt > :start""")
    boolean patientHasActive(Long patientId, Instant start, Instant end);

    @Query("""
            select a from Appointment a
            where a.dentist.id = :dentistId and a.status in (HELD, BOOKED)
              and a.startsAt < :end and a.endsAt > :start""")
    List<Appointment> findActive(Long dentistId, Instant start, Instant end);

    @Query("""
            select a from Appointment a
            join fetch a.dentist join fetch a.patient join fetch a.treatment
            where a.dentist.id = :dentistId and a.status in (HELD, BOOKED) and a.startsAt >= :now""")
    List<Appointment> findUpcomingActive(Long dentistId, Instant now);

    @Query("""
            select a from Appointment a
            where a.patient.id = :patientId and a.dentist.id = :dentistId and a.treatment.id = :treatmentId
              and a.startsAt = :startsAt and a.status = BOOKED""")
    Optional<Appointment> findSameBooking(Long patientId, Long dentistId, Long treatmentId, Instant startsAt);

    /** HELD and RELEASED rows belong to offers and are shown there instead. */
    @Query("""
            select a from Appointment a
            join fetch a.dentist join fetch a.patient join fetch a.treatment
            where a.patient.id = :patientId and a.status in (BOOKED, CANCELLED, NO_SHOW)
            order by a.startsAt desc""")
    List<Appointment> findHistory(Long patientId);

    @Query("""
            select a from Appointment a
            join fetch a.dentist join fetch a.patient join fetch a.treatment
            where a.startsAt >= :start and a.startsAt < :end
              and (:dentistId is null or a.dentist.id = :dentistId)
              and (:status is null or a.status = :status)
            order by a.startsAt, a.id""")
    List<Appointment> search(Instant start, Instant end, Long dentistId, AppointmentStatus status);
}
