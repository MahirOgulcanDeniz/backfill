package com.backfill.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class TimeRangeTest {

    @Test
    void adjacentRangesDoNotOverlap() {
        assertThat(range(0, 30).overlaps(range(30, 60))).isFalse();
        assertThat(range(0, 31).overlaps(range(30, 60))).isTrue();
    }

    @Test
    void mergeJoinsTouchingAndOverlappingRanges() {
        assertThat(TimeRange.merge(List.of(range(50, 70), range(0, 30), range(30, 40), range(35, 38))))
                .containsExactly(range(0, 40), range(50, 70));
    }

    @Test
    void subtractCutsOverlappingPiecesOnlyOnce() {
        assertThat(TimeRange.subtract(
                List.of(range(0, 60), range(90, 120)),
                List.of(range(10, 20), range(15, 30), range(50, 100))))
                .containsExactly(range(0, 10), range(30, 50), range(100, 120));
    }

    @Test
    void subtractCanRemoveEverything() {
        assertThat(TimeRange.subtract(List.of(range(10, 20)), List.of(range(0, 60)))).isEmpty();
    }

    private static TimeRange range(int startMinute, int endMinute) {
        return new TimeRange(Instant.ofEpochSecond(startMinute * 60L), Instant.ofEpochSecond(endMinute * 60L));
    }
}
