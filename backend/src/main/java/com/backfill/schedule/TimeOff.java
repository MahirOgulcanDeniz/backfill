package com.backfill.schedule;

import com.backfill.common.TimeRange;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class TimeOff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long dentistId;
    private Instant startsAt;
    private Instant endsAt;
    private String reason;

    protected TimeOff() {
    }

    public TimeOff(Long dentistId, TimeRange range, String reason) {
        this.dentistId = dentistId;
        this.startsAt = range.start();
        this.endsAt = range.end();
        this.reason = reason;
    }

    public TimeRange range() {
        return new TimeRange(startsAt, endsAt);
    }

    public Long getId() {
        return id;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public String getReason() {
        return reason;
    }
}
