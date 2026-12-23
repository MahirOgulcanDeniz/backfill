package com.backfill.appointment;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record BookingRequest(@NotNull Long dentistId, @NotNull Long treatmentId, @NotNull Instant startsAt) {
}
