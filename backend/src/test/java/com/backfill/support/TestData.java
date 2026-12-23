package com.backfill.support;

import com.backfill.appointment.AppointmentResponse;
import com.backfill.appointment.BookingRequest;
import com.backfill.appointment.BookingService;
import com.backfill.catalog.Dentist;
import com.backfill.catalog.DentistRepository;
import com.backfill.catalog.Treatment;
import com.backfill.catalog.TreatmentRepository;
import com.backfill.schedule.WorkingInterval;
import com.backfill.schedule.WorkingIntervalRepository;
import com.backfill.user.Role;
import com.backfill.user.User;
import com.backfill.user.UserRepository;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.test.context.TestComponent;

@TestComponent
public class TestData {

    private final UserRepository users;
    private final TreatmentRepository treatments;
    private final DentistRepository dentists;
    private final WorkingIntervalRepository workingIntervals;
    private final BookingService bookings;

    TestData(UserRepository users, TreatmentRepository treatments, DentistRepository dentists,
            WorkingIntervalRepository workingIntervals, BookingService bookings) {
        this.users = users;
        this.treatments = treatments;
        this.dentists = dentists;
        this.workingIntervals = workingIntervals;
        this.bookings = bookings;
    }

    public User patient(String name) {
        return user(name, Role.PATIENT);
    }

    public User admin() {
        return user("admin", Role.ADMIN);
    }

    private User user(String name, Role role) {
        return users.save(new User(name + "@example.com", "unusable", name, role, Instant.EPOCH));
    }

    public Treatment treatment(String name, int minutes) {
        return treatments.save(new Treatment(name, minutes, true));
    }

    /** Works every day 09:00-12:00 and 13:00-17:00. */
    public Dentist dentist(String name, Treatment... offered) {
        Dentist dentist = dentists.save(new Dentist(name, true, List.of(offered)));
        for (DayOfWeek day : DayOfWeek.values()) {
            hours(dentist, day, "09:00", "12:00");
            hours(dentist, day, "13:00", "17:00");
        }
        return dentist;
    }

    private void hours(Dentist dentist, DayOfWeek day, String start, String end) {
        workingIntervals.save(
                new WorkingInterval(dentist.getId(), day, LocalTime.parse(start), LocalTime.parse(end)));
    }

    public AppointmentResponse book(User patient, Dentist dentist, Treatment treatment, Instant startsAt) {
        return bookings.book(patient.getId(), new BookingRequest(dentist.getId(), treatment.getId(), startsAt))
                .appointment();
    }
}
