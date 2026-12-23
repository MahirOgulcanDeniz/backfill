package com.backfill.appointment;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.DentistRepository;
import com.backfill.catalog.Treatment;
import com.backfill.catalog.TreatmentRepository;
import com.backfill.common.ApiException;
import com.backfill.common.ClinicTime;
import com.backfill.common.ErrorCode;
import com.backfill.common.TimeRange;
import com.backfill.schedule.DentistCalendar;
import com.backfill.user.User;
import com.backfill.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates and cancels appointments. Two things keep a slot from being sold twice:
 * the dentist row is locked before the calendar is read, and exclusion constraints
 * in the database reject overlapping active rows whatever the code does.
 */
@Service
@Transactional
public class BookingService {

    public record BookingResult(AppointmentResponse appointment, boolean created) {
    }

    private final DentistRepository dentists;
    private final TreatmentRepository treatments;
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final DentistCalendar calendar;
    private final Clock clock;

    BookingService(DentistRepository dentists, TreatmentRepository treatments, UserRepository users,
            AppointmentRepository appointments, DentistCalendar calendar, Clock clock) {
        this.dentists = dentists;
        this.treatments = treatments;
        this.users = users;
        this.appointments = appointments;
        this.calendar = calendar;
        this.clock = clock;
    }

    /** Repeating an identical request (a double click) returns the existing appointment. */
    public BookingResult book(Long patientId, BookingRequest request) {
        Dentist dentist = dentists.findByIdForUpdate(request.dentistId())
                .orElseThrow(() -> ApiException.notFound("Dentist"));

        Optional<Appointment> existing = appointments.findSameBooking(
                patientId, request.dentistId(), request.treatmentId(), request.startsAt());
        if (existing.isPresent()) {
            return new BookingResult(AppointmentResponse.from(existing.get()), false);
        }

        Treatment treatment = treatments.findById(request.treatmentId())
                .orElseThrow(() -> ApiException.notFound("Treatment"));
        TimeRange range = TimeRange.ofMinutes(request.startsAt(), treatment.getDurationMinutes());
        requireBookable(dentist, treatment, range);

        User patient = users.findByIdForUpdate(patientId).orElseThrow(() -> ApiException.notFound("Patient"));
        if (appointments.patientHasActive(patientId, range.start(), range.end())) {
            throw new ApiException(ErrorCode.PATIENT_OVERLAP,
                    "You already have an appointment or a pending offer at this time");
        }
        Appointment appointment = appointments.saveAndFlush(
                Appointment.booked(dentist, patient, treatment, range.start(), clock.instant()));
        return new BookingResult(AppointmentResponse.from(appointment), true);
    }

    public AppointmentResponse cancelOwn(Long patientId, Long appointmentId) {
        return cancel(appointmentId, appointments.findDentistIdOfPatient(appointmentId, patientId));
    }

    public AppointmentResponse cancelAny(Long appointmentId) {
        return cancel(appointmentId, appointments.findDentistId(appointmentId));
    }

    public AppointmentResponse markNoShow(Long appointmentId) {
        Appointment appointment = lockAndLoad(appointmentId, appointments.findDentistId(appointmentId));
        appointment.markNoShow(clock.instant());
        return AppointmentResponse.from(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> historyOf(Long patientId) {
        return appointments.findHistory(patientId).stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> search(
            LocalDate from, LocalDate to, Long dentistId, AppointmentStatus status) {
        TimeRange days = ClinicTime.days(from, to);
        return appointments.search(days.start(), days.end(), dentistId, status).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    private AppointmentResponse cancel(Long appointmentId, Optional<Long> dentistId) {
        Appointment appointment = lockAndLoad(appointmentId, dentistId);
        appointment.cancel(clock.instant());
        return AppointmentResponse.from(appointment);
    }

    private Appointment lockAndLoad(Long appointmentId, Optional<Long> dentistId) {
        dentistId.flatMap(dentists::findByIdForUpdate).orElseThrow(() -> ApiException.notFound("Appointment"));
        return appointments.findById(appointmentId).orElseThrow(() -> ApiException.notFound("Appointment"));
    }

    private void requireBookable(Dentist dentist, Treatment treatment, TimeRange range) {
        if (!dentist.offers(treatment)) {
            throw new ApiException(ErrorCode.TREATMENT_NOT_OFFERED, "The dentist does not offer this treatment");
        }
        Instant now = clock.instant();
        if (!range.start().isAfter(now)) {
            throw new ApiException(ErrorCode.SLOT_IN_PAST, "The slot is in the past");
        }
        if (!ClinicTime.isOnGrid(range.start()) || !calendar.isOpen(dentist.getId(), range)) {
            throw new ApiException(ErrorCode.SLOT_NOT_BOOKABLE, "The dentist does not work at this time");
        }
        if (appointments.dentistHasActive(dentist.getId(), range.start(), range.end())) {
            throw new ApiException(ErrorCode.SLOT_TAKEN, "This slot has just been taken");
        }
    }
}
