package com.backfill.appointment;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.DentistRepository;
import com.backfill.catalog.Treatment;
import com.backfill.catalog.TreatmentRepository;
import com.backfill.common.ApiException;
import com.backfill.common.ClinicTime;
import com.backfill.common.TimeRange;
import com.backfill.schedule.DentistCalendar;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    public record Slot(Instant startsAt, Instant endsAt) {
    }

    private static final Duration STEP = Duration.ofMinutes(ClinicTime.SLOT_MINUTES);

    private final DentistRepository dentists;
    private final TreatmentRepository treatments;
    private final AppointmentRepository appointments;
    private final DentistCalendar calendar;
    private final Clock clock;

    AvailabilityService(DentistRepository dentists, TreatmentRepository treatments,
            AppointmentRepository appointments, DentistCalendar calendar, Clock clock) {
        this.dentists = dentists;
        this.treatments = treatments;
        this.appointments = appointments;
        this.calendar = calendar;
        this.clock = clock;
    }

    /** Free slots = working hours - time off - active appointments. */
    public List<Slot> freeSlots(Long dentistId, Long treatmentId, LocalDate date) {
        Dentist dentist = dentists.findById(dentistId).orElseThrow(() -> ApiException.notFound("Dentist"));
        Treatment treatment = treatments.findById(treatmentId)
                .orElseThrow(() -> ApiException.notFound("Treatment"));
        if (!dentist.offers(treatment)) {
            return List.of();
        }
        TimeRange day = ClinicTime.days(date, date);
        List<TimeRange> busy = appointments.findActive(dentistId, day.start(), day.end()).stream()
                .map(Appointment::range)
                .toList();
        List<TimeRange> free = TimeRange.subtract(calendar.openRanges(dentistId, date, date), busy);
        return slotsIn(free, treatment.getDurationMinutes(), clock.instant());
    }

    static List<Slot> slotsIn(List<TimeRange> freeRanges, int durationMinutes, Instant now) {
        List<Slot> slots = new ArrayList<>();
        Duration duration = Duration.ofMinutes(durationMinutes);
        for (TimeRange free : freeRanges) {
            Instant start = ClinicTime.ceilToGrid(free.start());
            for (; !start.plus(duration).isAfter(free.end()); start = start.plus(STEP)) {
                if (start.isAfter(now)) {
                    slots.add(new Slot(start, start.plus(duration)));
                }
            }
        }
        return slots;
    }
}
