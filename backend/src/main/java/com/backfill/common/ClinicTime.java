package com.backfill.common;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Everything is stored as an instant; calendar rules are evaluated in the clinic's time zone. */
public final class ClinicTime {

    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    public static final int SLOT_MINUTES = 15;

    private static final long SLOT_SECONDS = SLOT_MINUTES * 60L;

    private ClinicTime() {
    }

    public static LocalDate dateOf(Instant instant) {
        return instant.atZone(ZONE).toLocalDate();
    }

    public static Instant startOf(LocalDate date) {
        return date.atStartOfDay(ZONE).toInstant();
    }

    /** The whole of both days, from midnight of the first to midnight after the last. */
    public static TimeRange days(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "'from' must not be after 'to'");
        }
        return new TimeRange(startOf(from), startOf(to.plusDays(1)));
    }

    // The clinic's UTC offset is a multiple of 15 minutes, so the grid can be computed on epoch seconds.
    public static boolean isOnGrid(Instant instant) {
        return instant.getNano() == 0 && instant.getEpochSecond() % SLOT_SECONDS == 0;
    }

    public static Instant ceilToGrid(Instant instant) {
        if (isOnGrid(instant)) {
            return instant;
        }
        return Instant.ofEpochSecond((Math.floorDiv(instant.getEpochSecond(), SLOT_SECONDS) + 1) * SLOT_SECONDS);
    }
}
