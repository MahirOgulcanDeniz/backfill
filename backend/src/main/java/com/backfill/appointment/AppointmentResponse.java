package com.backfill.appointment;

import java.time.Instant;

public record AppointmentResponse(
        Long id,
        String dentistName,
        String patientName,
        String treatmentName,
        Instant startsAt,
        Instant endsAt,
        AppointmentStatus status) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDentist().getFullName(),
                appointment.getPatient().getFullName(),
                appointment.getTreatment().getName(),
                appointment.getStartsAt(),
                appointment.getEndsAt(),
                appointment.getStatus());
    }
}
