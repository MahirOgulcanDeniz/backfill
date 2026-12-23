package com.backfill.schedule;

import com.backfill.common.ClinicTime;
import com.backfill.common.TimeRange;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

/** Answers when a dentist is at work: weekly working hours minus time off. */
@Component
public class DentistCalendar {

    private final WorkingIntervalRepository workingIntervals;
    private final TimeOffRepository timeOffs;

    DentistCalendar(WorkingIntervalRepository workingIntervals, TimeOffRepository timeOffs) {
        this.workingIntervals = workingIntervals;
        this.timeOffs = timeOffs;
    }

    public List<TimeRange> openRanges(Long dentistId, LocalDate from, LocalDate to) {
        TimeRange days = ClinicTime.days(from, to);
        List<TimeRange> off = timeOffs.findOverlapping(dentistId, days.start(), days.end()).stream()
                .map(TimeOff::range)
                .toList();
        return TimeRange.subtract(workingRanges(workingIntervals.findByDentistId(dentistId), from, to), off);
    }

    public boolean isOpen(Long dentistId, TimeRange range) {
        LocalDate date = ClinicTime.dateOf(range.start());
        return openRanges(dentistId, date, date).stream().anyMatch(open -> open.contains(range));
    }

    /** Projects the weekly hours onto concrete dates. */
    static List<TimeRange> workingRanges(List<WorkingInterval> intervals, LocalDate from, LocalDate to) {
        return from.datesUntil(to.plusDays(1))
                .flatMap(date -> intervals.stream()
                        .filter(interval -> interval.getDayOfWeek() == date.getDayOfWeek())
                        .map(interval -> new TimeRange(
                                date.atTime(interval.getStartTime()).atZone(ClinicTime.ZONE).toInstant(),
                                date.atTime(interval.getEndTime()).atZone(ClinicTime.ZONE).toInstant())))
                .toList();
    }
}
