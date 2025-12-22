package com.technonext.map_service.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Locale;

public class DateTimeUtils {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC);

    public static String getIsoTimestamp() {
        return ISO_FORMATTER.format(Instant.now());
    }

    public static int getWeekOfYear(Instant creationTime) {
        return Math.toIntExact(WeekFields.of(Locale.getDefault())
                .weekOfYear()
                .getFrom(creationTime.atZone(ZoneId.systemDefault())));
    }

    public static Long getWeekOfYearPartitionValue(Instant time) {
        ZonedDateTime zonedDateTime = time.atZone(ZoneId.systemDefault());

        return (zonedDateTime.getYear() * 100L) +  WeekFields.of(Locale.getDefault())
                .weekOfYear()
                .getFrom(zonedDateTime);
    }
}
