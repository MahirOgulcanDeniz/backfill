package com.backfill.common;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Half-open range: the start is included, the end is not. */
public record TimeRange(Instant start, Instant end) {

    public TimeRange {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be before end");
        }
    }

    public static TimeRange ofMinutes(Instant start, int minutes) {
        return new TimeRange(start, start.plus(Duration.ofMinutes(minutes)));
    }

    public boolean overlaps(TimeRange other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public boolean contains(TimeRange other) {
        return !other.start.isBefore(start) && !other.end.isAfter(end);
    }

    public long minutes() {
        return Duration.between(start, end).toMinutes();
    }

    /** Sorts the ranges and joins those that overlap or touch. */
    public static List<TimeRange> merge(Collection<TimeRange> ranges) {
        List<TimeRange> merged = new ArrayList<>();
        for (TimeRange next : ranges.stream().sorted(Comparator.comparing(TimeRange::start)).toList()) {
            TimeRange last = merged.isEmpty() ? null : merged.getLast();
            if (last == null || next.start.isAfter(last.end)) {
                merged.add(next);
            } else if (next.end.isAfter(last.end)) {
                merged.set(merged.size() - 1, new TimeRange(last.start, next.end));
            }
        }
        return merged;
    }

    /** What is left of {@code from} after cutting out {@code cuts}. */
    public static List<TimeRange> subtract(Collection<TimeRange> from, Collection<TimeRange> cuts) {
        List<TimeRange> mergedCuts = merge(cuts);
        List<TimeRange> result = new ArrayList<>();
        for (TimeRange range : merge(from)) {
            Instant cursor = range.start;
            for (TimeRange cut : mergedCuts) {
                if (!cut.overlaps(range)) {
                    continue;
                }
                if (cursor.isBefore(cut.start)) {
                    result.add(new TimeRange(cursor, cut.start));
                }
                cursor = cut.end;
            }
            if (cursor.isBefore(range.end)) {
                result.add(new TimeRange(cursor, range.end));
            }
        }
        return result;
    }
}
