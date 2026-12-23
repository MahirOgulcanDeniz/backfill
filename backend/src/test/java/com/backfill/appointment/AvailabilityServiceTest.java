package com.backfill.appointment;

import static org.assertj.core.api.Assertions.assertThat;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.Treatment;
import com.backfill.common.ClinicTime;
import com.backfill.schedule.ScheduleDtos.TimeOffRequest;
import com.backfill.schedule.ScheduleService;
import com.backfill.support.IntegrationTest;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AvailabilityServiceTest extends IntegrationTest {

    @Autowired
    private AvailabilityService availability;

    @Autowired
    private ScheduleService schedule;

    @Autowired
    private BookingService bookings;

    private Treatment filling;
    private Dentist dentist;

    @BeforeEach
    void setUp() {
        filling = data.treatment("Filling", 60);
        dentist = data.dentist("Dr. A", filling);
    }

    @Test
    void slotsStopBeforeLunchAndAtTheEndOfTheDay() {
        assertThat(freeTimes(MONDAY)).containsExactly(
                "09:00", "09:15", "09:30", "09:45", "10:00", "10:15", "10:30", "10:45", "11:00",
                "13:00", "13:15", "13:30", "13:45", "14:00", "14:15", "14:30", "14:45", "15:00",
                "15:15", "15:30", "15:45", "16:00");
    }

    @Test
    void timeOffIsRemovedAndSlotsReturnToTheGridAfterwards() {
        schedule.addTimeOff(dentist.getId(),
                new TimeOffRequest(at(MONDAY, "10:00"), at(MONDAY, "15:20"), "Conference"));

        assertThat(freeTimes(MONDAY)).containsExactly("09:00", "15:30", "15:45", "16:00");
    }

    @Test
    void slotsMayTouchABookedAppointmentOnBothSides() {
        data.book(data.patient("p"), dentist, filling, at(MONDAY, "10:00"));

        assertThat(freeTimes(MONDAY)).startsWith("09:00", "11:00", "13:00");
    }

    @Test
    void cancelledAppointmentsDoNotBlock() {
        var patient = data.patient("p");
        var appointment = data.book(patient, dentist, filling, at(MONDAY, "10:00"));
        bookings.cancelOwn(patient.getId(), appointment.id());

        assertThat(freeTimes(MONDAY)).contains("09:15", "10:00", "10:45");
    }

    @Test
    void startedSlotsAreHidden() {
        clock.set(at(MONDAY, "15:30"));

        assertThat(freeTimes(MONDAY)).containsExactly("15:45", "16:00");
        assertThat(freeTimes(MONDAY.minusDays(1))).isEmpty();
    }

    @Test
    void treatmentNotOfferedByTheDentistHasNoSlots() {
        Treatment other = data.treatment("Implant", 30);

        assertThat(availability.freeSlots(dentist.getId(), other.getId(), MONDAY)).isEmpty();
    }

    private List<String> freeTimes(LocalDate date) {
        return availability.freeSlots(dentist.getId(), filling.getId(), date).stream()
                .map(slot -> slot.startsAt().atZone(ClinicTime.ZONE).toLocalTime().toString())
                .toList();
    }
}
