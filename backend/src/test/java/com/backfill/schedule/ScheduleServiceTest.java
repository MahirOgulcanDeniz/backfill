package com.backfill.schedule;

import static com.backfill.support.ApiErrors.assertFailsWith;
import static org.assertj.core.api.Assertions.assertThat;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.Treatment;
import com.backfill.common.ErrorCode;
import com.backfill.schedule.ScheduleDtos.IntervalDto;
import com.backfill.schedule.ScheduleDtos.TimeOffRequest;
import com.backfill.schedule.ScheduleDtos.WorkingHoursRequest;
import com.backfill.support.IntegrationTest;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ScheduleServiceTest extends IntegrationTest {

    @Autowired
    private ScheduleService schedule;

    private Dentist dentist;
    private Long appointmentId;

    @BeforeEach
    void setUp() {
        Treatment checkup = data.treatment("Check-up", 30);
        dentist = data.dentist("Dr. A", checkup);
        appointmentId = data.book(data.patient("ayse"), dentist, checkup, at(MONDAY, "14:00")).id();
    }

    @Test
    void timeOffCannotCoverAnActiveAppointment() {
        assertFailsWith(ErrorCode.TIME_OFF_CONFLICT, () -> schedule.addTimeOff(dentist.getId(),
                new TimeOffRequest(at(MONDAY, "14:15"), at(MONDAY, "17:00"), null)));

        var adjacent = schedule.addTimeOff(dentist.getId(),
                new TimeOffRequest(at(MONDAY, "14:30"), at(MONDAY, "17:00"), null));
        assertThat(adjacent.id()).isNotNull();
    }

    @Test
    void changingHoursKeepsAppointmentsAndReportsTheAffectedOnes() {
        var response = schedule.replaceWorkingHours(dentist.getId(), hours("09:00", "12:00"));

        assertThat(response.affectedAppointments()).extracting("id").containsExactly(appointmentId);
        assertThat(count("select count(*) from appointment where status = 'BOOKED'")).isEqualTo(1);
        assertThat(schedule.replaceWorkingHours(dentist.getId(), hours("09:00", "17:00")).affectedAppointments())
                .isEmpty();
    }

    @Test
    void overlappingHoursAreRejected() {
        var request = new WorkingHoursRequest(List.of(
                interval("09:00", "12:00"), interval("11:00", "17:00")));

        assertFailsWith(ErrorCode.VALIDATION_FAILED,
                () -> schedule.replaceWorkingHours(dentist.getId(), request));
    }

    private static WorkingHoursRequest hours(String start, String end) {
        return new WorkingHoursRequest(List.of(interval(start, end)));
    }

    private static IntervalDto interval(String start, String end) {
        return new IntervalDto(DayOfWeek.MONDAY, LocalTime.parse(start), LocalTime.parse(end));
    }
}
