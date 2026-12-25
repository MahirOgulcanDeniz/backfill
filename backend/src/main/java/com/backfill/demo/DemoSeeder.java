package com.backfill.demo;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.DentistRepository;
import com.backfill.catalog.Treatment;
import com.backfill.catalog.TreatmentRepository;
import com.backfill.common.ClinicTime;
import com.backfill.common.TimeRange;
import com.backfill.schedule.DentistCalendar;
import com.backfill.schedule.TimeOff;
import com.backfill.schedule.TimeOffRepository;
import com.backfill.schedule.WorkingInterval;
import com.backfill.schedule.WorkingIntervalRepository;
import com.backfill.user.Role;
import com.backfill.user.User;
import com.backfill.user.UserRepository;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Builds a fictional clinic with some history and a few upcoming days, relative to today. */
@Component
@ConditionalOnProperty("backfill.demo-mode")
class DemoSeeder {

    private static final int DAYS_OF_HISTORY = 45;
    private static final int DAYS_AHEAD = 12;
    private static final List<String> OTHER_PATIENTS = List.of(
            "Zeynep Kara", "Emre Şahin", "Deniz Aydın", "Burak Çelik", "Ece Doğan",
            "Kerem Aslan", "Melis Koç", "Onur Güneş", "Derya Polat", "Tolga Erdem");

    private record Row(Long dentistId, Long patientId, Long treatmentId, TimeRange range, String status) {
    }

    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final TreatmentRepository treatments;
    private final DentistRepository dentists;
    private final WorkingIntervalRepository workingIntervals;
    private final TimeOffRepository timeOffs;
    private final DentistCalendar calendar;
    private final Clock clock;

    DemoSeeder(JdbcTemplate jdbc, UserRepository users, TreatmentRepository treatments, DentistRepository dentists,
            WorkingIntervalRepository workingIntervals, TimeOffRepository timeOffs, DentistCalendar calendar,
            Clock clock) {
        this.jdbc = jdbc;
        this.users = users;
        this.treatments = treatments;
        this.dentists = dentists;
        this.workingIntervals = workingIntervals;
        this.timeOffs = timeOffs;
        this.calendar = calendar;
        this.clock = clock;
    }

    /** Users are kept, so tokens issued before a reset stay valid. */
    void replaceAll() {
        jdbc.execute("TRUNCATE dentist, treatment RESTART IDENTITY CASCADE");

        for (DemoAccount account : DemoAccount.values()) {
            findOrCreate(account.email(), account.fullName(), account.role());
        }
        User ayse = findOrCreate(DemoAccount.AYSE.email(), DemoAccount.AYSE.fullName(), Role.PATIENT);
        List<Long> others = new ArrayList<>();
        for (int i = 0; i < OTHER_PATIENTS.size(); i++) {
            others.add(findOrCreate("patient" + i + "@demo.invalid", OTHER_PATIENTS.get(i), Role.PATIENT).getId());
        }

        Treatment checkup = treatments.save(new Treatment("Kontrol muayenesi", 30, true));
        Treatment cleaning = treatments.save(new Treatment("Diş taşı temizliği", 45, true));
        Treatment filling = treatments.save(new Treatment("Dolgu", 60, true));
        Treatment rootCanal = treatments.save(new Treatment("Kanal tedavisi", 90, true));
        Treatment extraction = treatments.save(new Treatment("Diş çekimi", 45, true));

        Dentist elif = dentist("Dr. Elif Arslan", checkup, cleaning, filling);
        Dentist mert = dentist("Dr. Mert Kaya", checkup, rootCanal, extraction);
        Dentist selin = dentist("Dr. Selin Demir", checkup, cleaning, filling, rootCanal);

        LocalDate today = ClinicTime.dateOf(clock.instant());
        LocalDate leave = nextWeekday(today.plusDays(8));
        timeOffs.saveAndFlush(new TimeOff(selin.getId(), ClinicTime.days(leave, leave), "Kongre"));

        List<Row> rows = new ArrayList<>();
        LocalDate first = nextWeekday(today.plusDays(2));
        LocalDate second = nextWeekday(first.plusDays(1));
        LocalDate third = nextWeekday(second.plusDays(1));
        rows.add(booked(elif, ayse, filling, first, "10:00"));
        rows.add(booked(mert, ayse, checkup, second, "14:00"));
        rows.add(booked(elif, ayse, cleaning, third, "11:00"));

        Random random = new Random(42);
        for (Dentist dentist : List.of(elif, mert, selin)) {
            fillCalendar(dentist, others, today, rows, random);
        }
        insert(rows);
    }

    private void fillCalendar(Dentist dentist, List<Long> patients, LocalDate today, List<Row> rows, Random random) {
        List<Treatment> offered = dentist.getTreatments().stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .toList();
        List<TimeRange> openRanges = calendar.openRanges(
                dentist.getId(), today.minusDays(DAYS_OF_HISTORY), today.plusDays(DAYS_AHEAD));
        for (TimeRange open : openRanges) {
            Instant cursor = open.start();
            while (cursor.isBefore(open.end())) {
                boolean past = ClinicTime.dateOf(cursor).isBefore(today);
                Treatment treatment = offered.get(random.nextInt(offered.size()));
                TimeRange range = TimeRange.ofMinutes(cursor, treatment.getDurationMinutes());
                Long patientId = patients.get(random.nextInt(patients.size()));
                boolean wanted = random.nextInt(100) < (past ? 75 : 45);
                if (!wanted || !open.contains(range) || isBusy(rows, dentist.getId(), patientId, range)) {
                    cursor = cursor.plus(Duration.ofMinutes(ClinicTime.SLOT_MINUTES * 2L));
                    continue;
                }
                rows.add(new Row(dentist.getId(), patientId, treatment.getId(), range,
                        past ? pastStatus(random) : "BOOKED"));
                cursor = range.end();
            }
        }
    }

    private static String pastStatus(Random random) {
        int roll = random.nextInt(100);
        return roll < 80 ? "BOOKED" : roll < 93 ? "CANCELLED" : "NO_SHOW";
    }

    private static boolean isBusy(List<Row> rows, Long dentistId, Long patientId, TimeRange range) {
        return rows.stream().anyMatch(row -> row.range().overlaps(range)
                && (row.dentistId().equals(dentistId) || row.patientId().equals(patientId)));
    }

    private void insert(List<Row> rows) {
        jdbc.batchUpdate("""
                INSERT INTO appointment
                    (dentist_id, patient_id, treatment_id, starts_at, ends_at, status, created_at, cancelled_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""", rows, 200, (statement, row) -> {
            Instant start = row.range().start();
            Instant createdAt = start.minus(Duration.ofDays(20));
            statement.setLong(1, row.dentistId());
            statement.setLong(2, row.patientId());
            statement.setLong(3, row.treatmentId());
            statement.setTimestamp(4, Timestamp.from(start));
            statement.setTimestamp(5, Timestamp.from(row.range().end()));
            statement.setString(6, row.status());
            statement.setTimestamp(7, Timestamp.from(createdAt));
            statement.setTimestamp(8, "CANCELLED".equals(row.status())
                    ? Timestamp.from(start.minus(Duration.ofDays(1))) : null);
        });
    }

    private User findOrCreate(String email, String fullName, Role role) {
        return users.findByEmail(email).orElseGet(
                () -> users.save(new User(email, "no-password", fullName, role, clock.instant())));
    }

    private Dentist dentist(String fullName, Treatment... offered) {
        Dentist dentist = dentists.saveAndFlush(new Dentist(fullName, true, List.of(offered)));
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day.getValue() <= DayOfWeek.FRIDAY.getValue()) {
                workingIntervals.save(new WorkingInterval(dentist.getId(), day, LocalTime.of(9, 0), LocalTime.of(12, 30)));
                workingIntervals.save(new WorkingInterval(dentist.getId(), day, LocalTime.of(13, 30), LocalTime.of(18, 0)));
            }
        }
        return dentist;
    }

    private static Row booked(Dentist dentist, User patient, Treatment treatment, LocalDate date, String time) {
        Instant start = date.atTime(LocalTime.parse(time)).atZone(ClinicTime.ZONE).toInstant();
        return new Row(dentist.getId(), patient.getId(), treatment.getId(),
                TimeRange.ofMinutes(start, treatment.getDurationMinutes()), "BOOKED");
    }

    private static LocalDate nextWeekday(LocalDate date) {
        LocalDate candidate = date;
        while (candidate.getDayOfWeek().getValue() > DayOfWeek.FRIDAY.getValue()) {
            candidate = candidate.plusDays(1);
        }
        return candidate;
    }
}
