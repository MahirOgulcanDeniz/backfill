package com.backfill.appointment;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.Treatment;
import com.backfill.common.ApiException;
import com.backfill.common.ErrorCode;
import com.backfill.common.TimeRange;
import com.backfill.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Dentist dentist;

    @ManyToOne(fetch = FetchType.LAZY)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    private Treatment treatment;

    private Instant startsAt;
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    private Instant createdAt;
    private Instant cancelledAt;

    protected Appointment() {
    }

    private Appointment(Dentist dentist, User patient, Treatment treatment, Instant startsAt,
            AppointmentStatus status, Instant now) {
        TimeRange range = TimeRange.ofMinutes(startsAt, treatment.getDurationMinutes());
        this.dentist = dentist;
        this.patient = patient;
        this.treatment = treatment;
        this.startsAt = range.start();
        this.endsAt = range.end();
        this.status = status;
        this.createdAt = now;
    }

    public static Appointment booked(
            Dentist dentist, User patient, Treatment treatment, Instant startsAt, Instant now) {
        return new Appointment(dentist, patient, treatment, startsAt, AppointmentStatus.BOOKED, now);
    }

    public void cancel(Instant now) {
        if (status != AppointmentStatus.BOOKED || !now.isBefore(startsAt)) {
            throw new ApiException(ErrorCode.APPOINTMENT_NOT_CANCELLABLE,
                    "Only booked appointments that have not started can be cancelled");
        }
        status = AppointmentStatus.CANCELLED;
        cancelledAt = now;
    }

    public void markNoShow(Instant now) {
        if (status != AppointmentStatus.BOOKED || now.isBefore(startsAt)) {
            throw new ApiException(ErrorCode.APPOINTMENT_NOT_MARKABLE,
                    "Only booked appointments whose time has passed can be marked as no-show");
        }
        status = AppointmentStatus.NO_SHOW;
    }

    public TimeRange range() {
        return new TimeRange(startsAt, endsAt);
    }

    public Long getId() {
        return id;
    }

    public Dentist getDentist() {
        return dentist;
    }

    public User getPatient() {
        return patient;
    }

    public Treatment getTreatment() {
        return treatment;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public AppointmentStatus getStatus() {
        return status;
    }
}
