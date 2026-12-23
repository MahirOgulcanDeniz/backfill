package com.backfill.appointment;

public enum AppointmentStatus {
    /** Reserved for a waitlist offer that has not been answered yet. */
    HELD,
    BOOKED,
    CANCELLED,
    /** The offer was declined or expired. */
    RELEASED,
    NO_SHOW
}
