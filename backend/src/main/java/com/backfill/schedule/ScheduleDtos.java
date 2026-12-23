package com.backfill.schedule;

import com.backfill.appointment.AppointmentResponse;
import com.backfill.common.ClinicTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

public final class ScheduleDtos {

    private ScheduleDtos() {
    }

    public record IntervalDto(
            @NotNull DayOfWeek dayOfWeek, @NotNull LocalTime startTime, @NotNull LocalTime endTime) {

        @AssertTrue(message = "must start before it ends, on a 15-minute boundary")
        boolean isStartTimeValid() {
            return startTime == null || endTime == null
                    || (startTime.isBefore(endTime) && onGrid(startTime) && onGrid(endTime));
        }

        private static boolean onGrid(LocalTime time) {
            return time.toSecondOfDay() % (ClinicTime.SLOT_MINUTES * 60) == 0 && time.getNano() == 0;
        }

        boolean overlaps(IntervalDto other) {
            return dayOfWeek == other.dayOfWeek
                    && startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
        }

        static IntervalDto from(WorkingInterval interval) {
            return new IntervalDto(interval.getDayOfWeek(), interval.getStartTime(), interval.getEndTime());
        }
    }

    public record WorkingHoursRequest(@NotNull @Size(max = 50) List<@NotNull @Valid IntervalDto> intervals) {
    }

    /** {@code affectedAppointments} are kept although they now fall outside the working hours. */
    public record WorkingHoursResponse(List<IntervalDto> intervals, List<AppointmentResponse> affectedAppointments) {
    }

    public record TimeOffRequest(@NotNull Instant startsAt, @NotNull Instant endsAt, @Size(max = 200) String reason) {

        @AssertTrue(message = "must be before endsAt")
        boolean isStartsAtBeforeEnd() {
            return startsAt == null || endsAt == null || startsAt.isBefore(endsAt);
        }
    }

    public record TimeOffResponse(Long id, Instant startsAt, Instant endsAt, String reason) {

        static TimeOffResponse from(TimeOff timeOff) {
            return new TimeOffResponse(
                    timeOff.getId(), timeOff.getStartsAt(), timeOff.getEndsAt(), timeOff.getReason());
        }
    }
}
