package com.backfill.appointment;

import static com.backfill.support.ApiErrors.assertFailsWith;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.backfill.appointment.BookingService.BookingResult;
import com.backfill.catalog.Dentist;
import com.backfill.catalog.Treatment;
import com.backfill.common.ApiException;
import com.backfill.common.ErrorCode;
import com.backfill.support.IntegrationTest;
import com.backfill.user.User;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

class BookingServiceTest extends IntegrationTest {

    private static final Instant TWO_PM = at(MONDAY, "14:00");

    @Autowired
    private BookingService bookings;

    private Treatment checkup;
    private Dentist dentist;
    private User patient;

    @BeforeEach
    void setUp() {
        checkup = data.treatment("Check-up", 30);
        dentist = data.dentist("Dr. A", checkup);
        patient = data.patient("ayse");
    }

    @Test
    void onlyOneOfTwentySimultaneousRequestsGetsTheSlot() throws Exception {
        List<Callable<BookingResult>> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            User other = data.patient("patient" + i);
            requests.add(() -> bookings.book(other.getId(), request(dentist, TWO_PM)));
        }

        int succeeded = 0;
        int slotTaken = 0;
        for (Future<BookingResult> future : runTogether(requests)) {
            try {
                future.get();
                succeeded++;
            } catch (ExecutionException ex) {
                assertThat(ex.getCause()).isInstanceOf(ApiException.class);
                assertThat(((ApiException) ex.getCause()).code()).isEqualTo(ErrorCode.SLOT_TAKEN);
                slotTaken++;
            }
        }

        assertThat(succeeded).isEqualTo(1);
        assertThat(slotTaken).isEqualTo(19);
        assertThat(count("select count(*) from appointment")).isEqualTo(1);
    }

    @Test
    void doubleClickCreatesOneAppointment() throws Exception {
        Callable<BookingResult> click = () -> bookings.book(patient.getId(), request(dentist, TWO_PM));

        List<Future<BookingResult>> results = runTogether(List.of(click, click));

        BookingResult first = results.get(0).get();
        BookingResult second = results.get(1).get();
        assertThat(first.appointment().id()).isEqualTo(second.appointment().id());
        assertThat(first.created()).isNotEqualTo(second.created());
        assertThat(count("select count(*) from appointment")).isEqualTo(1);
    }

    @Test
    void aPatientCannotBookTwoDentistsAtOnce() throws Exception {
        Dentist second = data.dentist("Dr. B", checkup);

        List<Future<BookingResult>> results = runTogether(List.of(
                () -> bookings.book(patient.getId(), request(dentist, TWO_PM)),
                () -> bookings.book(patient.getId(), request(second, TWO_PM))));

        assertThat(results.stream().filter(result -> result.state() == Future.State.SUCCESS)).hasSize(1);
        Throwable failure = results.stream().filter(result -> result.state() == Future.State.FAILED)
                .findFirst().orElseThrow().exceptionNow();
        assertThat(((ApiException) failure).code()).isEqualTo(ErrorCode.PATIENT_OVERLAP);
    }

    @Test
    void adjacentAppointmentsAreAllowed() {
        data.book(patient, dentist, checkup, TWO_PM);
        data.book(patient, dentist, checkup, at(MONDAY, "14:30"));
        data.book(data.patient("can"), dentist, checkup, at(MONDAY, "13:30"));

        assertThat(count("select count(*) from appointment")).isEqualTo(3);
    }

    @Test
    void cancelledSlotCanBeBookedAgain() {
        var appointment = data.book(patient, dentist, checkup, TWO_PM);
        bookings.cancelOwn(patient.getId(), appointment.id());

        var rebooked = data.book(data.patient("can"), dentist, checkup, TWO_PM);

        assertThat(rebooked.status()).isEqualTo(AppointmentStatus.BOOKED);
    }

    @Test
    void rejectsSlotsThatCannotBeBooked() {
        assertRejected(ErrorCode.SLOT_IN_PAST, at(MONDAY.minusDays(1), "14:00"));
        assertRejected(ErrorCode.SLOT_NOT_BOOKABLE, at(MONDAY, "14:10"));
        assertRejected(ErrorCode.SLOT_NOT_BOOKABLE, at(MONDAY, "11:45"));
        assertRejected(ErrorCode.SLOT_NOT_BOOKABLE, at(MONDAY, "16:45"));

        Treatment implant = data.treatment("Implant", 30);
        assertFailsWith(ErrorCode.TREATMENT_NOT_OFFERED, () -> data.book(patient, dentist, implant, TWO_PM));
    }

    @Test
    void appointmentsCanBeCancelledOnlyUntilTheyStart() {
        var appointment = data.book(patient, dentist, checkup, TWO_PM);

        clock.set(TWO_PM);
        assertFailsWith(ErrorCode.APPOINTMENT_NOT_CANCELLABLE,
                () -> bookings.cancelOwn(patient.getId(), appointment.id()));

        clock.set(TWO_PM.minusSeconds(1));
        assertThat(bookings.cancelOwn(patient.getId(), appointment.id()).status())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void noShowIsOnlyPossibleOnceTheAppointmentHasStarted() {
        var appointment = data.book(patient, dentist, checkup, TWO_PM);

        assertFailsWith(ErrorCode.APPOINTMENT_NOT_MARKABLE, () -> bookings.markNoShow(appointment.id()));

        clock.set(TWO_PM);
        assertThat(bookings.markNoShow(appointment.id()).status()).isEqualTo(AppointmentStatus.NO_SHOW);
    }

    @Test
    void databaseRejectsOverlapsEvenWithoutTheApplicationChecks() {
        data.book(patient, dentist, checkup, TWO_PM);
        User other = data.patient("can");

        assertThatThrownBy(() -> jdbc.update("""
                insert into appointment (dentist_id, patient_id, treatment_id, starts_at, ends_at, status, created_at)
                values (?, ?, ?, ?, ?, 'HELD', now())""",
                dentist.getId(), other.getId(), checkup.getId(),
                Timestamp.from(at(MONDAY, "14:15")), Timestamp.from(at(MONDAY, "14:45"))))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("appointment_dentist_no_overlap");
    }

    private void assertRejected(ErrorCode code, Instant startsAt) {
        assertFailsWith(code, () -> data.book(patient, dentist, checkup, startsAt));
    }

    private BookingRequest request(Dentist with, Instant startsAt) {
        return new BookingRequest(with.getId(), checkup.getId(), startsAt);
    }
}
